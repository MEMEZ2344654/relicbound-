package com.relicbound.ability;

import com.relicbound.Relicbound;
import com.relicbound.affix.ArtifactAffixes;
import com.relicbound.artifact.Artifacts;
import com.relicbound.config.ServerConfig;
import com.relicbound.progression.Progression;
import com.relicbound.skill.Skills;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.UseCooldown;

import java.util.Optional;

/** Cooldowns of abilities. They use Minecraft's item cooldowns, which are sent to the client already, under names of their own. */
public final class AbilityCooldowns {
    private static final double MAX_REDUCTION = 0.7;

    private AbilityCooldowns() {
    }

    /** Runs the ability if it is ready and starts its cooldown if it did something. */
    public static void tryActivate(ServerPlayer player, Ability ability, int level) {
        if (player.getCooldowns().isOnCooldown(probe(ability)) || !ability.activate(player, level + Skills.abilityLevelBonus(Progression.get(player)))) {
            return;
        }
        int ticks = totalTicks(player, ability);
        if (ticks > 0) {
            player.getCooldowns().addCooldown(group(ability), ticks);
        }
    }

    /** From 1 right after use down to 0 when ready. */
    public static float remaining(Player player, Ability ability, float partialTick) {
        return player.getCooldowns().getCooldownPercent(probe(ability), partialTick);
    }

    /** The full cooldown for this player, after settings, Wisdom, skills and artifacts. */
    public static int totalTicks(Player player, Ability ability) {
        double reduction = Math.min(MAX_REDUCTION,
            Skills.cooldownReduction(Progression.get(player)) + Artifacts.total(player, ArtifactAffixes.TIMELESS));
        return (int) Math.round(ability.cooldownTicks() * ServerConfig.ABILITY_COOLDOWN.get() * (1.0 - reduction));
    }

    private static Identifier group(Ability ability) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "ability/" + ability.name());
    }

    /** Minecraft looks cooldowns up by item, so this makes one that belongs to the ability's group. */
    private static ItemStack probe(Ability ability) {
        ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.USE_COOLDOWN, new UseCooldown(1.0F, Optional.of(group(ability))));
        return stack;
    }
}
