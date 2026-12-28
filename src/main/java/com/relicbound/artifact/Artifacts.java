package com.relicbound.artifact;

import com.relicbound.affix.Affix;
import com.relicbound.affix.AffixRoll;
import com.relicbound.affix.Affixes;
import com.relicbound.affix.ArtifactAffixes;
import com.relicbound.artifact.Artifact.Effect;
import com.relicbound.artifact.ability.AbyssalGazeAbility;
import com.relicbound.artifact.ability.AshenShroudAbility;
import com.relicbound.artifact.ability.BloodOfferingAbility;
import com.relicbound.artifact.ability.CataclysmAbility;
import com.relicbound.artifact.ability.GoldenTouchAbility;
import com.relicbound.artifact.ability.ReleaseSoulsAbility;
import com.relicbound.artifact.ability.RewindAbility;
import com.relicbound.artifact.ability.StormSurgeAbility;
import com.relicbound.config.ServerConfig;
import com.relicbound.progression.Progression;
import com.relicbound.race.Races;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Every artifact, and what the ones a player wears add up to. */
public final class Artifacts {
    /** Player levels at which the three slots open. */
    private static final int[] SLOT_LEVELS = {5, 15, 30};
    public static final int SLOTS = SLOT_LEVELS.length;

    private static final int MAX_XP_AT_ONCE = 150;

    public static final Artifact CRIMSON_CHALICE = new Artifact("crimson_chalice", 0xE0405A, new BloodOfferingAbility(),
        List.of(new Effect(ArtifactAffixes.BLOOD_THIRST, 0.06F)),
        List.of(new Effect(ArtifactAffixes.PARCHED, 0.5F)));
    public static final Artifact CROWN_OF_ASH = new Artifact("crown_of_ash", 0xFF7A2A, new AshenShroudAbility(),
        List.of(new Effect(Affixes.DAMAGE, 0.14F)),
        List.of(new Effect(ArtifactAffixes.WATER_BANE, 1.0F)));
    public static final Artifact MISERS_HAND = new Artifact("misers_hand", 0xFFD23D, new GoldenTouchAbility(),
        List.of(new Effect(Affixes.LUCK, 1.5F), new Effect(Affixes.RARITY_FIND, 0.15F)),
        List.of(new Effect(Affixes.FRAIL, -6.0F)));
    public static final Artifact TITANS_FIST = new Artifact("titans_fist", 0xB0A08A, new CataclysmAbility(),
        List.of(new Effect(Affixes.ARMOR_POINTS, 4.0F), new Effect(Affixes.KNOCKBACK_RESISTANCE, 0.25F), new Effect(Affixes.ATTACK_DAMAGE, 1.5F)),
        List.of(new Effect(Affixes.HEAVY, -0.15F)));
    public static final Artifact EYE_OF_THE_ABYSS = new Artifact("eye_of_the_abyss", 0x5AD0E0, new AbyssalGazeAbility(),
        List.of(new Effect(Affixes.CRIT_CHANCE, 0.1F), new Effect(ArtifactAffixes.ABYSS_SIGHT, 0.0F)),
        List.of(new Effect(ArtifactAffixes.SUNBLIND, 0.25F)));
    public static final Artifact STORMHEART_IDOL = new Artifact("stormheart_idol", 0x8FD0FF, new StormSurgeAbility(),
        List.of(new Effect(ArtifactAffixes.CHAIN_LIGHTNING, 0.2F), new Effect(Affixes.MOVEMENT_SPEED, 0.08F)),
        List.of(new Effect(Affixes.BRITTLE, -4.0F), new Effect(ArtifactAffixes.BRITTLE_BONES, 0.5F)));
    public static final Artifact HOURGLASS_OF_REGRET = new Artifact("hourglass_of_regret", 0xE8D29A, new RewindAbility(),
        List.of(new Effect(ArtifactAffixes.TIMELESS, 0.12F), new Effect(Affixes.ATTACK_SPEED, 0.05F)),
        List.of(new Effect(ArtifactAffixes.RAVENOUS, 1.0F)));
    public static final Artifact GRAVE_LANTERN = new Artifact("grave_lantern", 0x7DF0B0, new ReleaseSoulsAbility(),
        List.of(new Effect(ArtifactAffixes.SOUL_KEEPER, 0.01F)),
        List.of(new Effect(ArtifactAffixes.HOLLOW, 0.2F)));

    /** In the order of the creative inventory. */
    public static final List<Artifact> ALL = List.of(CRIMSON_CHALICE, CROWN_OF_ASH, MISERS_HAND, TITANS_FIST, EYE_OF_THE_ABYSS, STORMHEART_IDOL,
        HOURGLASS_OF_REGRET, GRAVE_LANTERN);

    private Artifacts() {
    }

    // --- Worn artifacts --------------------------------------------------------------------------------------------

    public static int slotLevel(int slot) {
        return SLOT_LEVELS[slot];
    }

    public static boolean isSlotOpen(Player player, int slot) {
        return Progression.meetsLevel(player, SLOT_LEVELS[slot]);
    }

    /** What is in a slot and works right now, or an empty stack. A client only knows its own player's artifacts. */
    public static ItemStack worn(Player player, int slot) {
        ItemStack stack = ItemStack.EMPTY;
        if (player instanceof ServerPlayer serverPlayer) {
            stack = ArtifactPouch.of(serverPlayer).getItem(slot);
        } else if (player.isLocalPlayer()) {
            stack = ClientArtifacts.worn(slot);
        }
        return stack.getItem() instanceof ArtifactItem && isSlotOpen(player, slot) ? stack : ItemStack.EMPTY;
    }

    /** Powers and curses of all worn artifacts. */
    public static List<AffixRoll> rolls(Player player) {
        List<AffixRoll> rolls = new ArrayList<>();
        for (int slot = 0; slot < SLOTS; slot++) {
            if (worn(player, slot).getItem() instanceof ArtifactItem item) {
                ArtifactState state = ArtifactItem.state(worn(player, slot));
                rolls.addAll(item.artifact().powers(state));
                float mercy = Races.likesArtifact(player, item.artifact().name()) ? Races.ARTIFACT_AFFINITY : 1.0F;
                item.artifact().curses(state).forEach(roll -> rolls.add(new AffixRoll(roll.name(), roll.value() * mercy)));
            }
        }
        return rolls;
    }

    public static float total(Player player, Affix affix) {
        float total = 0.0F;
        for (AffixRoll roll : rolls(player)) {
            total += roll.name().equals(affix.name()) ? roll.value() : 0.0F;
        }
        return total;
    }

    /** Worn artifacts grow along with their owner. */
    public static void addXp(ServerPlayer player, double amount) {
        int gained = (int) Math.round(Math.min(amount, MAX_XP_AT_ONCE) * ServerConfig.ARTIFACT_XP.get());
        if (gained <= 0) {
            return;
        }
        ArtifactPouch pouch = ArtifactPouch.of(player);
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = worn(player, slot);
            if (stack.isEmpty() || ArtifactItem.state(stack).isMaxLevel()) {
                continue;
            }
            ArtifactState before = ArtifactItem.state(stack);
            ArtifactState after = before.withXp(gained);
            ItemStack grown = stack.copy();
            ArtifactItem.setState(grown, after);
            pouch.setItem(slot, grown);
            if (after.level() > before.level()) {
                player.sendSystemMessage(Component.translatable("gui.relicbound.artifact.level_up", grown.getHoverName(), after.level())
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
                player.level().playSound(null, player.blockPosition(), ModSounds.ARTIFACT_WHISPER.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
                if (after.isMaxLevel()) {
                    Progression.award(player, "progression/artifact_mastered");
                }
            }
        }
    }
}
