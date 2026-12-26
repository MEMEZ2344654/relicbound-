package com.relicbound.npc;

import com.relicbound.network.ModNetwork;
import com.relicbound.network.NpcPacket;
import com.relicbound.npc.Personality.Tone;
import com.relicbound.progression.Progression;
import com.relicbound.quest.Quest;
import com.relicbound.quest.Quests;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Races;
import com.relicbound.village.Reputation;
import com.relicbound.village.Resident;
import com.relicbound.village.Settlement;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Conversations. The server decides what is said and what happens; the client only shows it. */
public final class NpcTalk {
    /** What a player can do in a conversation. */
    public enum Action {
        ABOUT,
        VILLAGE,
        RUMOR,
        /** Lets the NPC ask their question of the day. */
        ASK,
        KIND,
        JOKE,
        BLUNT,
        SHOP,
        SUPPORT,
        ACCEPT,
        TURN_IN,
        BYE
    }

    // How many lines of each kind there are in the language file.
    private static final int GREETINGS = 2;
    private static final int RACE_GREETING_CHANCE = 4;
    private static final int ABOUT_LINES = 2;
    private static final int RUMORS = 16;
    public static final int QUESTIONS = 8;

    private static final int GOOD_ANSWER = 4;
    private static final int OTHER_ANSWER = 1;
    public static final int SUPPORT_PRICE = 16;
    private static final int SUPPORT_REPUTATION = 5;
    private static final int SUPPORT_PROSPERITY = 15;

    private NpcTalk() {
    }

    static void start(ServerPlayer player, VillageNpc npc) {
        Settlement village = npc.settlement();
        if (npc.isTalking() && npc.partner() != player) {
            player.displayClientMessage(Component.translatable("gui.relicbound.npc.busy", npc.getName()), true);
            return;
        }
        if (village != null && village.standing(player) == Reputation.HOSTILE) {
            player.displayClientMessage(Component.translatable("dialogue.relicbound.hostile", npc.getName()).withStyle(ChatFormatting.RED), true);
            npc.playSound(SoundEvents.VILLAGER_NO, 1.0F, npc.getVoicePitch());
            return;
        }
        npc.listenTo(player);
        npc.playSound(SoundEvents.VILLAGER_AMBIENT, 1.0F, npc.getVoicePitch());
        send(player, npc, greeting(player, npc, village), -1);
    }

    private static Component say(String key, ServerPlayer player, VillageNpc npc) {
        Settlement village = npc.settlement();
        return Component.translatable("dialogue.relicbound." + key, player.getName(), village == null ? "" : village.name(), npc.getName());
    }

    private static Component greeting(ServerPlayer player, VillageNpc npc, @Nullable Settlement village) {
        if (village != null && village.event() != null && npc.getRandom().nextBoolean()) {
            return say("event." + village.event().type().getSerializedName(), player, npc);
        }
        ActiveRace race = Races.of(player);
        if (race != null && npc.getRandom().nextInt(RACE_GREETING_CHANCE) == 0) {
            // Races from data packs may have no greeting of their own.
            return Component.translatableWithFallback("dialogue.relicbound.greeting.race." + race.id().getPath(),
                Component.translatable("dialogue.relicbound.greeting.race", player.getName(), race.formName()).getString(), player.getName(), race.formName());
        }
        String mood = "mid";
        if (village != null) {
            Reputation standing = village.standing(player);
            mood = standing.isAtLeast(Reputation.FRIENDLY) ? "high" : standing.isAtLeast(Reputation.NEUTRAL) ? "mid" : "low";
        }
        return say("greeting." + npc.personality().getSerializedName() + "." + mood + "." + npc.getRandom().nextInt(GREETINGS), player, npc);
    }

    /** Handles what a player chose. Never trusts that they are really in a conversation. */
    public static void act(ServerPlayer player, VillageNpc npc, Action action, String argument) {
        Settlement village = npc.settlement();
        if (action == Action.BYE) {
            npc.stopListening(player);
            return;
        }
        if (npc.partner() != player || !npc.canTalkTo(player)) {
            return;
        }
        npc.listenTo(player);
        RandomSource random = npc.getRandom();
        switch (action) {
            case ABOUT -> send(player, npc, say("about." + npc.profession().getSerializedName() + "." + random.nextInt(ABOUT_LINES), player, npc), -1);
            case VILLAGE -> send(player, npc, aboutVillage(player, npc, village), -1);
            case RUMOR -> send(player, npc, say("rumor." + random.nextInt(RUMORS), player, npc), -1);
            case ASK -> {
                if (canAsk(player, npc)) {
                    int question = questionOfTheDay(npc);
                    send(player, npc, say("question." + question, player, npc), question);
                }
            }
            case KIND -> answer(player, npc, village, Tone.KIND);
            case JOKE -> answer(player, npc, village, Tone.JOKE);
            case BLUNT -> answer(player, npc, village, Tone.BLUNT);
            case SHOP -> npc.openShop(player);
            case SUPPORT -> support(player, npc, village);
            case ACCEPT -> accept(player, npc, village, argument);
            case TURN_IN -> turnIn(player, npc, village, argument);
            case BYE -> {
            }
        }
    }

    private static Component aboutVillage(ServerPlayer player, VillageNpc npc, @Nullable Settlement village) {
        if (village == null) {
            return say("village.none", player, npc);
        }
        return village.construction() != null ? Component.translatable("dialogue.relicbound.village.building", village.name(), village.construction().type().displayName())
            : say("village." + village.level(), player, npc);
    }

    // --- Questions -------------------------------------------------------------------------------------------------

    private static String chatKey(VillageNpc npc) {
        return "chat/" + npc.getUUID();
    }

    private static boolean canAsk(ServerPlayer player, VillageNpc npc) {
        return npc.settlement() != null && !Quests.didToday(player, chatKey(npc));
    }

    private static int questionOfTheDay(VillageNpc npc) {
        return Math.floorMod(npc.getUUID().hashCode() + (int) (npc.level().getDayTime() / 24000L) * 31, QUESTIONS);
    }

    /** Everyone likes to be answered, but each personality likes one way best. */
    private static void answer(ServerPlayer player, VillageNpc npc, @Nullable Settlement village, Tone tone) {
        if (village == null || !canAsk(player, npc)) {
            return;
        }
        Quests.rememberToday(player, chatKey(npc));
        boolean liked = npc.personality().likes() == tone;
        village.addReputation(player, liked ? GOOD_ANSWER : OTHER_ANSWER);
        if (liked) {
            player.level().sendParticles(ParticleTypes.HEART, npc.getX(), npc.getY(1.0) + 0.3, npc.getZ(), 5, 0.3, 0.2, 0.3, 0.0);
        }
        send(player, npc, say("reaction." + npc.personality().getSerializedName() + (liked ? ".good" : ".other"), player, npc), -1);
    }

    /** Emeralds help the village grow. */
    private static void support(ServerPlayer player, VillageNpc npc, @Nullable Settlement village) {
        if (village == null || npc.profession() != NpcProfession.STEWARD) {
            return;
        }
        if (!player.hasInfiniteMaterials() && player.getInventory().countItem(Items.EMERALD) < SUPPORT_PRICE) {
            send(player, npc, Component.translatable("dialogue.relicbound.support.poor", SUPPORT_PRICE), -1);
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(Items.EMERALD), SUPPORT_PRICE, player.inventoryMenu.getCraftSlots());
        }
        village.addReputation(player, SUPPORT_REPUTATION);
        village.addProsperity(player.level(), SUPPORT_PROSPERITY);
        Progression.award(player, "progression/patron");
        send(player, npc, say("support.done", player, npc), -1);
    }

    // --- Quests ----------------------------------------------------------------------------------------------------

    private static List<NpcView.Entry> quests(ServerPlayer player, VillageNpc npc, @Nullable Settlement village) {
        List<NpcView.Entry> entries = new ArrayList<>();
        Resident resident = npc.resident();
        if (village == null || resident == null) {
            return entries;
        }
        for (Quest quest : Quests.forPerson(player, village, npc.profession())) {
            entries.add(new NpcView.Entry(quest, quest.isDone(player) ? NpcView.State.READY : NpcView.State.ACTIVE));
        }
        Quests.offers(player, village, resident).forEach(offer -> entries.add(new NpcView.Entry(offer, NpcView.State.OFFER)));
        return entries;
    }

    private static void accept(ServerPlayer player, VillageNpc npc, @Nullable Settlement village, String id) {
        Resident resident = npc.resident();
        if (village == null || resident == null) {
            return;
        }
        Quest offer = Quests.offers(player, village, resident).stream().filter(quest -> quest.id().equals(id)).findFirst().orElse(null);
        if (offer == null) {
            return;
        }
        Component problem = Quests.accept(player, offer);
        send(player, npc, problem != null ? problem : say("accepted." + npc.personality().getSerializedName(), player, npc), -1);
    }

    private static void turnIn(ServerPlayer player, VillageNpc npc, @Nullable Settlement village, String id) {
        if (village != null && Quests.turnIn(player, village, npc.profession(), id)) {
            npc.playSound(SoundEvents.VILLAGER_CELEBRATE, 1.0F, npc.getVoicePitch());
            player.level().sendParticles(ParticleTypes.HAPPY_VILLAGER, npc.getX(), npc.getY(1.0), npc.getZ(), 10, 0.4, 0.4, 0.4, 0.0);
            send(player, npc, say("thanks." + npc.personality().getSerializedName(), player, npc), -1);
        }
    }

    private static void send(ServerPlayer player, VillageNpc npc, Component speech, int question) {
        Settlement village = npc.settlement();
        ModNetwork.sendToPlayer(player, new NpcPacket(new NpcView(npc.getId(), npc.getName().getString(), npc.profession(), npc.personality(),
            village == null ? "" : village.name(), village == null ? 0 : village.level(), village == null ? 0 : village.reputation(player.getUUID()),
            speech, question, canAsk(player, npc), quests(player, npc, village))));
    }
}
