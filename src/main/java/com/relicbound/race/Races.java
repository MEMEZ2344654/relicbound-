package com.relicbound.race;

import com.relicbound.ability.Ability;
import com.relicbound.affix.AffixRoll;
import com.relicbound.affix.Affixes;
import com.relicbound.armor.WornArmor;
import com.relicbound.config.ServerConfig;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.RaceMenuPacket;
import com.relicbound.network.RacePacket;
import com.relicbound.network.RacePowersPacket;
import com.relicbound.network.RaceRequirementsPacket;
import com.relicbound.progression.PlayerStat;
import com.relicbound.progression.Progression;
import com.relicbound.rarity.GearCategory;
import com.relicbound.realm.Realm;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reads and changes players' races. All changes go through here, on the server, and are saved and sent right away.
 *
 * <p>Races have no levels or experience of their own. They follow the character level.
 */
public final class Races {
    private static final String SAVE_KEY = "relicbound:race";
    /** Racial abilities are ready sooner in the armor a race likes. */
    public static final float ARMOR_AFFINITY = 0.2F;
    public static final float REALM_AFFINITY = 0.1F;
    /** Artifacts a race gets along with are only this cruel to it. */
    public static final float ARTIFACT_AFFINITY = 0.5F;

    /** @param active the race that {@code data} describes, or null if there is none */
    private record Loaded(ServerPlayer owner, PlayerRace data, @Nullable ActiveRace active) {
        private static Loaded of(ServerPlayer owner, PlayerRace data) {
            Race race = data.race().map(registry(owner)::getValue).orElse(null);
            return new Loaded(owner, data, race == null ? null : ActiveRace.of(data.race().get(), race, data.stage(), data.element()));
        }
    }

    private static final Map<UUID, Loaded> LOADED = new HashMap<>();

    private Races() {
    }

    // --- Reading ---------------------------------------------------------------------------------------------------

    public static Registry<Race> registry(Player player) {
        return player.registryAccess().lookupOrThrow(Race.REGISTRY);
    }

    /** All races that are turned on, in the order of the menu. */
    public static List<Map.Entry<Identifier, Race>> enabled(Player player) {
        return registry(player).entrySet().stream().map(entry -> Map.entry(entry.getKey().identifier(), entry.getValue()))
            .filter(entry -> !ServerConfig.contains(ServerConfig.DISABLED_RACES, entry.getKey()))
            .sorted(Comparator.comparingInt((Map.Entry<Identifier, Race> entry) -> entry.getValue().order()).thenComparing(entry -> entry.getKey().toString())).toList();
    }

    public static PlayerRace data(ServerPlayer player) {
        return loaded(player).data;
    }

    private static Loaded loaded(ServerPlayer player) {
        Loaded loaded = LOADED.get(player.getUUID());
        // Respawning makes a new player object, which brings the saved race along.
        if (loaded == null || loaded.owner != player) {
            loaded = Loaded.of(player, load(player));
            LOADED.put(player.getUUID(), loaded);
        }
        return loaded;
    }

    /** A player's race, or null if they have none. Works on both sides, and on clients for other players too. */
    public static @Nullable ActiveRace of(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return ClientRaces.of(player);
        }
        return loaded(serverPlayer).active;
    }

    public static boolean is(Player player, Identifier race) {
        ActiveRace active = of(player);
        return active != null && active.id().equals(race);
    }

    /** Whether a player has no race yet, or has not chosen a variant of it. */
    public static boolean isUndecided(ServerPlayer player) {
        ActiveRace active = of(player);
        return active == null || active.needsElement();
    }

    /** Whether a player still has to choose, and may not do anything else. */
    public static boolean isChoosing(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return ClientRaces.mustChoose();
        }
        return ServerConfig.REQUIRE_RACE.get() && player.getClass() == ServerPlayer.class && isUndecided(serverPlayer) && !(of(serverPlayer) == null && enabled(player).isEmpty());
    }

    /** Racial stat points. They are never mixed with the points a player spends. */
    public static double stat(Player player, PlayerStat stat) {
        ActiveRace active = of(player);
        int points = active == null ? 0 : active.form().stat(stat);
        return points * (points < 0 ? ServerConfig.RACE_WEAKNESSES : ServerConfig.RACE_BONUSES).get();
    }

    /** What racial stats and the realm add to an attack. */
    public static List<AffixRoll> rolls(ServerPlayer player, @Nullable GearCategory weapon) {
        List<AffixRoll> rolls = new ArrayList<>(RaceEffects.rolls(player));
        PlayerStat damage = weapon == null || weapon == GearCategory.MELEE ? PlayerStat.STRENGTH : weapon == GearCategory.RANGED ? PlayerStat.PRECISION : null;
        if (damage != null && stat(player, damage) != 0.0) {
            rolls.add(new AffixRoll(Affixes.DAMAGE.name(), (float) (stat(player, damage) * damage.perPoint())));
        }
        double precision = stat(player, PlayerStat.PRECISION);
        if (precision != 0.0) {
            rolls.add(new AffixRoll(Affixes.CRIT_CHANCE.name(), (float) precision * PlayerStat.CRIT_CHANCE_PER_PRECISION));
        }
        ActiveRace active = of(player);
        if (active != null && active.race().affinity().realm().isPresent() && active.race().affinity().realm().get() == Realm.of(player.level())) {
            rolls.add(new AffixRoll(Affixes.DAMAGE.name(), REALM_AFFINITY));
        }
        return rolls;
    }

    /** How much shorter cooldowns are. Can be negative. */
    public static double cooldownReduction(Player player, boolean racialAbility) {
        double reduction = stat(player, PlayerStat.WISDOM) * PlayerStat.WISDOM.perPoint();
        return racialAbility && wearsFavoriteArmor(player) ? reduction + ARMOR_AFFINITY : reduction;
    }

    public static boolean wearsFavoriteArmor(Player player) {
        ActiveRace active = of(player);
        WornArmor worn = active == null || active.race().affinity().armor().isEmpty() ? null : WornArmor.of(player);
        return worn != null && worn.set().name().equals(active.race().affinity().armor().get());
    }

    public static boolean likesArtifact(Player player, String artifact) {
        ActiveRace active = of(player);
        return active != null && active.race().affinity().artifact().filter(artifact::equals).isPresent();
    }

    /** What a player learned from the tree of their race. A client only knows its own player's. */
    public static RacePowers powers(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return data(serverPlayer).powers();
        }
        return player.isLocalPlayer() ? ClientRaces.powers() : RacePowers.NONE;
    }

    /** How much better an ability is than usual. */
    public static RaceNode.Upgrade upgrade(Player player, Ability ability) {
        ActiveRace active = of(player);
        return active == null ? RaceNode.Upgrade.NONE : powers(player).upgrade(active.race(), ability);
    }

    // --- Learning --------------------------------------------------------------------------------------------------

    public static void learn(ServerPlayer player, String name) {
        ActiveRace active = of(player);
        RaceNode node = active == null ? null : active.race().tree().stream().filter(one -> one.name().equals(name)).findFirst().orElse(null);
        if (node == null || !powers(player).canLearn(active.race(), node, Progression.get(player).level())) {
            return;
        }
        changePowers(player, powers(player).withLearned(active.race(), node));
        RaceEffects.celebrate(player, active.race().color(), false);
        player.level().playSound(null, player.blockPosition(), ModSounds.SKILL_LEARNED.get(), SoundSource.PLAYERS, 0.8F, 0.85F);
        if (node.ability().isPresent()) {
            Progression.award(player, "race/first_power");
        }
        if (active.race().tree().stream().allMatch(powers(player)::knows)) {
            Progression.award(player, "race/all_powers");
        }
    }

    /** For commands. Learns everything, whatever the level. */
    public static void learnAll(ServerPlayer player) {
        ActiveRace active = of(player);
        if (active != null) {
            RacePowers powers = powers(player);
            for (RaceNode node : active.race().tree()) {
                powers = powers.knows(node) ? powers : powers.withLearned(active.race(), node);
            }
            changePowers(player, powers);
        }
    }

    /** Puts an ability on one of the keys. */
    public static void setKey(ServerPlayer player, String ability, int slot) {
        ActiveRace active = of(player);
        if (active != null) {
            changePowers(player, powers(player).withKey(active.race(), ability, slot));
        }
    }

    /** Gives back all race points. */
    public static void resetPowers(ServerPlayer player) {
        if (!powers(player).equals(RacePowers.NONE)) {
            changePowers(player, RacePowers.NONE);
        }
    }

    /** Someone who lost levels can not keep what those had paid for. */
    public static void checkPowers(ServerPlayer player) {
        ActiveRace active = of(player);
        int level = Progression.get(player).level();
        if (active != null && (powers(player).free(active.race(), level) < 0 || powers(player).known(active.race()).anyMatch(node -> node.level() > level))) {
            resetPowers(player);
        }
    }

    private static void changePowers(ServerPlayer player, RacePowers powers) {
        store(player, data(player).withPowers(powers));
        RaceEffects.update(player);
        sendPowers(player);
    }

    private static void sendPowers(ServerPlayer player) {
        ModNetwork.sendToPlayer(player, new RacePowersPacket(powers(player)));
    }

    // --- Availability ----------------------------------------------------------------------------------------------

    /** What a player still needs before they may choose a race. Empty if nothing. */
    private static List<Requirements.Status> locks(ServerPlayer player, Identifier id, Race race) {
        if (ServerConfig.contains(ServerConfig.OPEN_RACES, id) || data(player).unlocked().contains(id)) {
            return List.of();
        }
        if (ServerConfig.contains(ServerConfig.LOCKED_RACES, id)) {
            return List.of(new Requirements.Status(Component.translatable("requirement.relicbound.admin"), 0, 1));
        }
        return race.unlock().map(unlock -> unlock.check(player, 0, null)).orElse(List.of());
    }

    public static boolean isAvailable(ServerPlayer player, Identifier id) {
        return enabled(player).stream().filter(entry -> entry.getKey().equals(id)).findFirst()
            .map(entry -> locks(player, id, entry.getValue()).stream().allMatch(Requirements.Status::isMet)).orElse(false);
    }

    public static void openMenu(ServerPlayer player) {
        List<ClientRaces.Choice> choices = new ArrayList<>();
        if (of(player) != null) {
            // Only the variant is missing.
            ModNetwork.sendToPlayer(player, new RaceMenuPacket(isChoosing(player), List.of(new ClientRaces.Choice(of(player).id(), true, List.of()))));
            return;
        }
        for (Map.Entry<Identifier, Race> entry : enabled(player)) {
            List<Requirements.Status> locks = locks(player, entry.getKey(), entry.getValue());
            choices.add(new ClientRaces.Choice(entry.getKey(), locks.stream().allMatch(Requirements.Status::isMet), locks));
        }
        ModNetwork.sendToPlayer(player, new RaceMenuPacket(isChoosing(player), choices));
    }

    // --- Changing --------------------------------------------------------------------------------------------------

    /** Whether a race has a variant of this name. Races without variants only know the empty name. */
    public static boolean hasElement(ServerPlayer player, Identifier id, String element) {
        Race race = registry(player).getValue(id);
        return race != null && (race.elements().isEmpty() ? element.isEmpty() : race.element(element) != null);
    }

    /**
     * A player's own choice. Only possible once, and only for races that are open to them. Players who have their race already,
     * but no variant of it, can still choose that.
     */
    public static boolean choose(ServerPlayer player, Identifier id, String element) {
        ActiveRace before = of(player);
        if (!isUndecided(player) || !hasElement(player, id, element) || (before == null ? !isAvailable(player, id) : !before.id().equals(id))) {
            return false;
        }
        boolean wasHealthy = player.getHealth() >= player.getMaxHealth();
        change(player, before == null ? data(player).withRace(id, element) : data(player).withElement(element));
        if (wasHealthy) {
            player.setHealth(player.getMaxHealth());
        }
        ActiveRace active = of(player);
        RaceEffects.celebrate(player, active.race().color(), false);
        Progression.award(player, "race/chosen");
        player.level().playSound(null, player.blockPosition(), ModSounds.RACE_CHOSEN.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("gui.relicbound.race.chosen", active.name().withColor(active.race().color())));
        return true;
    }

    /** For commands. Works for every race, also for those that are turned off. */
    public static void set(ServerPlayer player, Identifier id) {
        set(player, id, "");
    }

    /** For commands. Without an element, players of a race that has some have to choose one. */
    public static void set(ServerPlayer player, Identifier id, String element) {
        change(player, data(player).withRace(id, element));
        if (of(player) != null && of(player).needsElement()) {
            openMenu(player);
        }
    }

    /** For commands. Changes the variant and keeps the evolution. */
    public static void setElement(ServerPlayer player, String element) {
        change(player, data(player).withElement(element));
    }

    /** For commands. The player has to choose again. */
    public static void reset(ServerPlayer player) {
        change(player, data(player).withoutRace());
        openMenu(player);
    }

    public static void unlock(ServerPlayer player, Identifier id) {
        change(player, data(player).withUnlocked(id));
        if (of(player) == null) {
            openMenu(player);
        }
    }

    /** What the next evolution needs. Empty if there is none. */
    public static List<Requirements.Status> requirements(ServerPlayer player) {
        ActiveRace active = of(player);
        return active == null || active.isFinal() ? List.of()
            : active.race().form(active.stage() + 1).requirements().check(player, data(player).trial(), active.race().trial().description());
    }

    public static void sendRequirements(ServerPlayer player) {
        ModNetwork.sendToPlayer(player, new RaceRequirementsPacket(requirements(player)));
    }

    /** Takes a player to the next form if they have everything it needs. */
    public static boolean evolve(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || of(player) == null || of(player).isFinal()
            || !requirements(player).stream().allMatch(Requirements.Status::isMet)) {
            return false;
        }
        if (!player.hasInfiniteMaterials()) {
            of(player).race().form(of(player).stage() + 1).requirements().pay(player);
        }
        advance(player);
        return true;
    }

    /** Evolves without asking for anything. */
    public static boolean advance(ServerPlayer player) {
        ActiveRace before = of(player);
        if (before == null || before.isFinal()) {
            return false;
        }
        change(player, data(player).withStage(before.stage() + 1));
        ActiveRace after = of(player);
        player.setHealth(player.getMaxHealth());
        RaceEffects.celebrate(player, after.race().color(), true);
        player.level().playSound(null, player.blockPosition(), ModSounds.RACE_EVOLVED.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        player.level().getServer().getPlayerList().broadcastSystemMessage(
            Component.translatable("gui.relicbound.race.evolved", player.getDisplayName(), after.formName().withColor(after.race().color())), false);
        Progression.award(player, "race/evolved");
        if (after.isFinal()) {
            Progression.award(player, "race/final_form");
        }
        return true;
    }

    /** For commands. Back to the first form. */
    public static void resetEvolution(ServerPlayer player) {
        change(player, data(player).withStage(0));
    }

    /** Counts something toward the trial, if it is what the player's race has to do. */
    public static void onTrial(ServerPlayer player, RaceTrial trial) {
        ActiveRace active = of(player);
        if (active == null || active.race().trial() != trial || active.isFinal()) {
            return;
        }
        int needed = active.race().form(active.stage() + 1).requirements().trial();
        int done = data(player).trial() + 1;
        if (done > needed) {
            return;
        }
        store(player, data(player).withTrial(done));
        if (done == needed) {
            player.sendSystemMessage(Component.translatable("gui.relicbound.race.trial_done").withColor(active.race().color()));
        }
    }

    private static void change(ServerPlayer player, PlayerRace data) {
        BeastForms.end(player);
        store(player, data);
        RaceEffects.update(player);
        Progression.refresh(player);
        RacePacket packet = packet(player);
        player.level().getServer().getPlayerList().getPlayers().forEach(other -> ModNetwork.sendToPlayer(other, packet));
        sendPowers(player);
        sendRequirements(player);
    }

    // --- Saving and sending ----------------------------------------------------------------------------------------

    private static void store(ServerPlayer player, PlayerRace data) {
        LOADED.put(player.getUUID(), Loaded.of(player, data));
        PlayerRace.CODEC.encodeStart(NbtOps.INSTANCE, data).ifSuccess(tag -> {
            CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
            persisted.put(SAVE_KEY, tag);
            player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, persisted);
        });
    }

    private static PlayerRace load(ServerPlayer player) {
        Tag tag = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).get(SAVE_KEY);
        return tag == null ? PlayerRace.NONE : PlayerRace.CODEC.parse(NbtOps.INSTANCE, tag).resultOrPartial().orElse(PlayerRace.NONE);
    }

    static void unload(ServerPlayer player) {
        LOADED.remove(player.getUUID());
    }

    private static RacePacket packet(ServerPlayer player) {
        ActiveRace active = of(player);
        return new RacePacket(player.getUUID(), active == null ? null : active.id(), active == null ? 0 : active.stage(), active == null || active.element() == null ? "" : active.element().name());
    }

    /** Tells a new player about everyone, and everyone about the new player. */
    static void join(ServerPlayer player) {
        for (ServerPlayer other : player.level().getServer().getPlayerList().getPlayers()) {
            ModNetwork.sendToPlayer(player, packet(other));
            if (other != player) {
                ModNetwork.sendToPlayer(other, packet(player));
            }
        }
        ModNetwork.sendToPlayer(player, packet(player));
        sendPowers(player);
        BeastForms.join(player);
        RaceEffects.update(player);
        if (isChoosing(player) || of(player) != null && of(player).needsElement()) {
            openMenu(player);
        }
    }
}
