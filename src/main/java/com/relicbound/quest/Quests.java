package com.relicbound.quest;

import com.relicbound.Relicbound;
import com.relicbound.config.ServerConfig;
import com.relicbound.item.ModItems;
import com.relicbound.loot.GearRoller;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.QuestLogPacket;
import com.relicbound.npc.NpcProfession;
import com.relicbound.progression.Progression;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.RaceTrial;
import com.relicbound.race.Races;
import com.relicbound.sound.ModSounds;
import com.relicbound.village.Resident;
import com.relicbound.village.Settlement;
import com.relicbound.village.SettlementManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

/** Offers, tracks and rewards quests. Everything happens here, on the server, and is saved and sent right away. */
public final class Quests {
    private static final String SAVE_KEY = "relicbound:quests";
    private static final TagKey<Item> GEAR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "loot/fine"));

    private static final int OFFERS = 2;
    private static final int STEWARD_OFFERS = 3;
    private static final double SHARE_DISTANCE = 32.0;
    private static final double DELIVERY_DISTANCE = 3000.0;

    private record Loaded(ServerPlayer owner, QuestLog log) {
    }

    private static final Map<UUID, Loaded> LOADED = new HashMap<>();

    private Quests() {
    }

    public static QuestLog get(ServerPlayer player) {
        Loaded loaded = LOADED.get(player.getUUID());
        // Respawning makes a new player object, which brings the saved log along.
        if (loaded == null || loaded.owner != player) {
            loaded = new Loaded(player, load(player));
            LOADED.put(player.getUUID(), loaded);
        }
        return loaded.log;
    }

    private static void change(ServerPlayer player, QuestLog log) {
        LOADED.put(player.getUUID(), new Loaded(player, log));
        QuestLog.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), log).ifSuccess(tag -> {
            CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
            persisted.put(SAVE_KEY, tag);
            player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, persisted);
        });
        sync(player);
    }

    private static QuestLog load(ServerPlayer player) {
        Tag tag = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).get(SAVE_KEY);
        return tag == null ? QuestLog.EMPTY
            : QuestLog.CODEC.parse(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag).resultOrPartial().orElse(QuestLog.EMPTY);
    }

    static void sync(ServerPlayer player) {
        ModNetwork.sendToPlayer(player, new QuestLogPacket(get(player)));
    }

    static void unload(ServerPlayer player) {
        LOADED.remove(player.getUUID());
    }

    /** For commands. */
    public static void reset(ServerPlayer player) {
        change(player, QuestLog.EMPTY);
    }

    // --- Things that work once a day -------------------------------------------------------------------------------

    private static long today(ServerPlayer player) {
        return player.level().getServer().overworld().getDayTime() / 24000L;
    }

    public static boolean didToday(ServerPlayer player, String what) {
        return get(player).didToday(what, today(player));
    }

    public static void rememberToday(ServerPlayer player, String what) {
        change(player, get(player).withDoneToday(what, today(player)));
    }

    public static void rememberVillage(ServerPlayer player, Settlement village) {
        change(player, get(player).withVillage(GlobalPos.of(player.level().dimension(), village.center())));
    }

    // --- Offers ----------------------------------------------------------------------------------------------------

    /** What someone offers a player today. The same day always gives the same offers. */
    public static List<Quest> offers(ServerPlayer player, Settlement village, Resident giver) {
        QuestLog log = get(player);
        long day = today(player);
        List<Quest> offers = new ArrayList<>();
        List<Map.Entry<Identifier, QuestTemplate>> pool = new ArrayList<>();
        for (Map.Entry<Identifier, QuestTemplate> entry : QuestTemplates.all().entrySet()) {
            QuestTemplate template = entry.getValue();
            if (!template.givers().contains(giver.profession()) || !meets(player, village, template)) {
                continue;
            }
            if (!template.story()) {
                pool.add(entry);
                continue;
            }
            boolean known = log.stories().contains(entry.getKey().toString()) || log.active().stream().anyMatch(quest -> quest.template().equals(entry.getKey()));
            boolean ready = template.requires().map(before -> log.stories().contains(before.toString())).orElse(true);
            if (!known && ready && offers.isEmpty()) {
                addOffer(offers, player, village, giver, entry, "story/" + entry.getKey(), RandomSource.create(village.id().getLeastSignificantBits()));
            }
        }
        int wanted = giver.profession() == NpcProfession.STEWARD ? STEWARD_OFFERS : OFFERS;
        RandomSource random = RandomSource.create(village.id().getMostSignificantBits() ^ day * 341873128712L ^ giver.profession().ordinal() * 132897987541L);
        for (int index = 0; index < wanted && !pool.isEmpty(); index++) {
            Map.Entry<Identifier, QuestTemplate> picked = pick(pool, random);
            pool.remove(picked);
            String id = village.id() + "/" + giver.profession().getSerializedName() + "/" + day + "/" + index;
            RandomSource own = RandomSource.create(random.nextLong());
            if (log.find(id) == null && !log.didToday(id, day)) {
                addOffer(offers, player, village, giver, picked, id, own);
            }
        }
        return offers;
    }

    private static boolean meets(ServerPlayer player, Settlement village, QuestTemplate template) {
        int level = Progression.get(player).level();
        ActiveRace race = Races.of(player);
        if (template.needs().race().isPresent() && (race == null || !race.id().equals(template.needs().race().get()))
            || template.needs().raceStage() > (race == null ? 0 : race.stage())) {
            return false;
        }
        return level >= template.needs().minLevel() && level <= template.needs().maxLevel() && village.level() >= template.needs().villageLevel()
            && village.reputation(player.getUUID()) >= template.needs().reputation();
    }

    private static Map.Entry<Identifier, QuestTemplate> pick(List<Map.Entry<Identifier, QuestTemplate>> pool, RandomSource random) {
        int roll = random.nextInt(pool.stream().mapToInt(entry -> entry.getValue().weight()).sum());
        for (Map.Entry<Identifier, QuestTemplate> entry : pool) {
            roll -= entry.getValue().weight();
            if (roll < 0) {
                return entry;
            }
        }
        return pool.getLast();
    }

    private static void addOffer(List<Quest> offers, ServerPlayer player, Settlement village, Resident giver, Map.Entry<Identifier, QuestTemplate> entry, String id,
                                 RandomSource random) {
        QuestTemplate template = entry.getValue();
        Optional<Quest.Person> recipient = Optional.empty();
        if (template.type() == QuestType.DELIVER) {
            recipient = recipient(player, village, giver, template.target(), random);
            if (recipient.isEmpty()) {
                return;
            }
        }
        int count = template.type() == QuestType.DELIVER ? 1 : template.minCount() + random.nextInt(Math.max(1, template.maxCount() - template.minCount() + 1));
        QuestRewards base = template.rewards();
        QuestRewards rewards = new QuestRewards(base.xp(), base.emeralds() + Math.round(count * template.rewardPerItem()), base.reputation(), base.prosperity(), base.gear(), base.items());
        offers.add(new Quest(id, entry.getKey(), template.type(), template.target(), count, 0, rewards, person(village, giver), recipient, template.story()));
    }

    private static Quest.Person person(Settlement village, Resident resident) {
        return new Quest.Person(village.id(), village.name(), village.center(), resident.profession(), resident.name());
    }

    /** Someone in another village the player knows, or else someone in the same one. */
    private static Optional<Quest.Person> recipient(ServerPlayer player, Settlement village, Resident giver, String profession, RandomSource random) {
        List<Quest.Person> far = new ArrayList<>();
        List<Quest.Person> near = new ArrayList<>();
        for (Settlement other : SettlementManager.get(player.level()).villages()) {
            for (Resident resident : other.residents()) {
                if (!resident.profession().getSerializedName().equals(profession) || other == village && resident.profession() == giver.profession()) {
                    continue;
                }
                if (other == village) {
                    near.add(person(other, resident));
                } else if (other.center().closerThan(village.center(), DELIVERY_DISTANCE)) {
                    far.add(person(other, resident));
                }
            }
        }
        List<Quest.Person> people = far.isEmpty() ? near : far;
        return people.isEmpty() ? Optional.empty() : Optional.of(people.get(random.nextInt(people.size())));
    }

    // --- Taking and finishing --------------------------------------------------------------------------------------

    /** Returns why it is not possible, or null. */
    public static @Nullable Component accept(ServerPlayer player, Quest offer) {
        QuestLog log = get(player);
        if (log.active().size() >= ServerConfig.MAX_QUESTS.get()) {
            return Component.translatable("gui.relicbound.quest.too_many", log.active().size(), Component.keybind("key.relicbound.journal"));
        }
        if (log.find(offer.id()) != null) {
            return null;
        }
        log = log.withQuest(offer);
        change(player, offer.story() ? log : log.withDoneToday(offer.id(), today(player)));
        if (offer.type() == QuestType.DELIVER) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.SEALED_PARCEL.get()));
        }
        player.level().playSound(null, player.blockPosition(), ModSounds.QUEST_ACCEPTED.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
        return null;
    }

    public static void abandon(ServerPlayer player, String id) {
        Quest quest = get(player).find(id);
        if (quest != null) {
            if (quest.type() == QuestType.DELIVER) {
                takeParcel(player);
            }
            change(player, get(player).withoutQuest(quest));
        }
    }

    public static void track(ServerPlayer player, String id) {
        QuestLog log = get(player);
        change(player, log.withTracked(log.tracked().equals(id) || log.find(id) == null ? "" : id));
    }

    /** Takes what a quest asked for. Takes nothing and returns false if there is not enough. */
    private static boolean takeItems(ServerPlayer player, Quest quest) {
        if (quest.type() != QuestType.GATHER && quest.type() != QuestType.DELIVER) {
            return true;
        }
        Predicate<ItemStack> wanted = quest.type() == QuestType.GATHER ? quest::wants : stack -> stack.is(ModItems.SEALED_PARCEL.get());
        Inventory inventory = player.getInventory();
        Container grid = player.inventoryMenu.getCraftSlots();
        int before = inventory.clearOrCountMatchingItems(wanted, 0, grid);
        if (before < quest.count()) {
            return false;
        }
        inventory.clearOrCountMatchingItems(wanted, quest.count(), grid);
        refresh(player);
        if (before - inventory.clearOrCountMatchingItems(wanted, 0, grid) < quest.count()) {
            return false;
        }
        player.sendSystemMessage(Component.translatable("gui.relicbound.quest.taken", quest.count(), quest.icon().getHoverName()).withStyle(ChatFormatting.GRAY));
        return true;
    }

    /** Sends the whole inventory again, so that a player never sees items that are gone. */
    private static void refresh(ServerPlayer player) {
        player.getInventory().setChanged();
        player.inventoryMenu.slotsChanged(player.inventoryMenu.getCraftSlots());
        player.inventoryMenu.sendAllDataToRemote();
        if (player.containerMenu != player.inventoryMenu) {
            player.containerMenu.sendAllDataToRemote();
        }
    }

    private static void takeParcel(ServerPlayer player) {
        player.getInventory().clearOrCountMatchingItems(stack -> stack.is(ModItems.SEALED_PARCEL.get()), 1, player.inventoryMenu.getCraftSlots());
        refresh(player);
    }

    /** Quests a player can hand in to someone. */
    public static List<Quest> forPerson(ServerPlayer player, Settlement village, NpcProfession profession) {
        return get(player).active().stream().filter(quest -> quest.turnIn().village().equals(village.id()) && quest.turnIn().profession() == profession).toList();
    }

    public static boolean turnIn(ServerPlayer player, Settlement village, NpcProfession profession, String id) {
        Quest quest = forPerson(player, village, profession).stream().filter(other -> other.id().equals(id)).findFirst().orElse(null);
        if (quest == null || !quest.isDone(player)) {
            return false;
        }
        // Nothing is paid out before the items are really gone.
        if (!takeItems(player, quest)) {
            player.sendSystemMessage(Component.translatable("gui.relicbound.quest.not_taken").withStyle(ChatFormatting.RED));
            return false;
        }
        change(player, get(player).withFinished(quest));
        reward(player, village, quest);
        Races.onTrial(player, RaceTrial.FINISHED_QUEST);
        return true;
    }

    private static void reward(ServerPlayer player, Settlement here, Quest quest) {
        QuestRewards rewards = quest.rewards();
        Settlement village = SettlementManager.byId(player.level(), quest.giver().village());
        if (village == null) {
            village = here;
        }
        village.addReputation(player, rewards.reputation());
        village.addProsperity(player.level(), rewards.prosperity());
        if (village != here) {
            here.addReputation(player, rewards.reputation() / 2);
        }
        if (rewards.emeralds() > 0) {
            give(player, new ItemStack(Items.EMERALD, rewards.emeralds()));
        }
        rewards.items().forEach(reward -> give(player, reward.stack()));
        if (rewards.gear() >= 0) {
            BuiltInRegistries.ITEM.get(GEAR).flatMap(gear -> gear.getRandomElement(player.getRandom())).ifPresent(item -> {
                ItemStack stack = new ItemStack(item);
                GearRoller.roll(stack, GearRoller.Source.LOOT, GearRoller.luck(player), rewards.gear(), player.getRandom());
                give(player, stack);
            });
        }
        Progression.addXp(player, rewards.xp());
        player.sendSystemMessage(Component.translatable("gui.relicbound.quest.finished", quest.title()).withStyle(ChatFormatting.GREEN));
        player.level().playSound(null, player.blockPosition(), ModSounds.QUEST_FINISHED.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        Progression.award(player, "progression/first_quest");
        if (get(player).total() >= 25) {
            Progression.award(player, "progression/many_quests");
        }
        if (quest.story() && QuestTemplates.all().values().stream().noneMatch(template -> template.requires().filter(quest.template()::equals).isPresent())) {
            Progression.award(player, "progression/story_told");
        }
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        while (!stack.isEmpty()) {
            player.getInventory().placeItemBackInInventory(stack.split(stack.getMaxStackSize()));
        }
    }

    // --- Progress --------------------------------------------------------------------------------------------------

    /** Counts for everyone nearby who has such a quest. */
    static void onSlain(ServerPlayer killer, EntityType<?> mob) {
        for (ServerPlayer player : List.copyOf(killer.level().players())) {
            if (player == killer || player.isAlive() && !player.isSpectator() && player.distanceTo(killer) < SHARE_DISTANCE) {
                advance(player, quest -> quest.type() == QuestType.SLAY && quest.counts(mob));
            }
        }
    }

    /** @param dungeon the dungeon's name */
    public static void onDungeonCleared(ServerPlayer player, String dungeon) {
        advance(player, quest -> quest.type() == QuestType.DUNGEON && (quest.target().equals("any") || quest.target().equals(dungeon)));
    }

    private static void advance(ServerPlayer player, Predicate<Quest> matches) {
        QuestLog log = get(player);
        List<Quest> moving = log.active().stream().filter(quest -> quest.progress() < quest.count() && matches.test(quest)).toList();
        if (moving.isEmpty()) {
            return;
        }
        change(player, log.withActive(quest -> moving.contains(quest) ? quest.withProgress(quest.progress() + 1) : quest));
        for (Quest quest : moving) {
            if (quest.progress() + 1 >= quest.count()) {
                player.displayClientMessage(Component.translatable("gui.relicbound.quest.ready", quest.title(), quest.turnIn().name()).withStyle(ChatFormatting.GREEN), true);
                player.level().playSound(null, player.blockPosition(), ModSounds.QUEST_ACCEPTED.get(), SoundSource.PLAYERS, 0.7F, 1.4F);
            }
        }
    }
}
