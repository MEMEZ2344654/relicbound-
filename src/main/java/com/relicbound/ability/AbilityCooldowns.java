package com.relicbound.ability;

import com.relicbound.Relicbound;
import com.relicbound.affix.AbilityAffix;
import com.relicbound.affix.ArtifactAffixes;
import com.relicbound.armor.WornArmor;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.Artifacts;
import com.relicbound.config.ServerConfig;
import com.relicbound.mastery.Masteries;
import com.relicbound.primordial.PrimordialAbility;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialPowers;
import com.relicbound.primordial.Primordials;
import com.relicbound.progression.Progression;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Races;
import com.relicbound.race.ability.RacialAbility;
import com.relicbound.rarity.Gear;
import com.relicbound.skill.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.UseCooldown;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Cooldowns of abilities. They use Minecraft's item cooldowns, which are sent to the client already, under names of their own. */
public final class AbilityCooldowns {
    private static final double MAX_REDUCTION = 0.7;

    private AbilityCooldowns() {
    }

    /** Runs the ability if it is ready and starts its cooldown if it did something. If not, the player is told why. */
    public static boolean tryActivate(ServerPlayer player, Ability ability, int level) {
        if (player.getCooldowns().isOnCooldown(probe(ability))) {
            int seconds = (int) Math.ceil(remaining(player, ability, 0.0F) * totalTicks(player, ability) / 20.0F);
            tell(player, Component.translatable("gui.relicbound.ability.cooldown", ability.displayName(), seconds));
            return false;
        }
        if (!ability.activate(player, level + Skills.abilityLevelBonus(Progression.get(player)))) {
            tell(player, Component.translatable("gui.relicbound.ability.nothing", ability.displayName()));
            return false;
        }
        if (!ability.coolsDownLater()) {
            start(player, ability);
        }
        return true;
    }

    public static void start(ServerPlayer player, Ability ability) {
        int ticks = totalTicks(player, ability);
        if (ticks > 0) {
            player.getCooldowns().addCooldown(group(ability), ticks);
        }
    }

    /** Says above the hotbar why an ability did not work. */
    public static void tell(ServerPlayer player, MutableComponent text) {
        player.displayClientMessage(text.withStyle(ChatFormatting.RED), true);
    }

    /** From 1 right after use down to 0 when ready. */
    public static float remaining(Player player, Ability ability, float partialTick) {
        return player.getCooldowns().getCooldownPercent(probe(ability), partialTick);
    }

    /** The full cooldown for this player, after settings, Wisdom, skills and artifacts. */
    public static int totalTicks(Player player, Ability ability) {
        double reduction = Math.min(MAX_REDUCTION,
            Skills.cooldownReduction(Progression.get(player)) + Races.cooldownReduction(player, ability instanceof RacialAbility)
                + (ability instanceof RacialAbility ? Races.upgrade(player, ability).cooldown() : 0.0) + Artifacts.total(player, ArtifactAffixes.TIMELESS)
                + (ability instanceof PrimordialAbility power && Primordials.resonates(player, power.element()) ? Primordials.DRAGON_COOLDOWN : 0.0));
        return (int) Math.round(ability.cooldownTicks() * ServerConfig.ABILITY_COOLDOWN.get() * (1.0 - reduction));
    }

    /** Makes everything the player can use right now ready again, except for one ability. */
    public static void refreshAll(ServerPlayer player, String except) {
        List<Ability> abilities = new ArrayList<>();
        WornArmor worn = WornArmor.of(player);
        if (worn != null) {
            abilities.add(worn.set().ability());
        }
        abilities.add(AbilityAffix.find(Gear.get(player.getMainHandItem())));
        abilities.add(Skills.equippedAbility(Progression.get(player)));
        for (int slot = 0; slot < Artifacts.SLOTS; slot++) {
            if (Artifacts.worn(player, slot).getItem() instanceof ArtifactItem item) {
                abilities.add(item.artifact().ability());
            }
        }
        PrimordialElement element = Primordials.held(player);
        if (element != null) {
            // The greatest power is too great for this.
            abilities.addAll(PrimordialPowers.of(element).subList(0, 2));
        }
        abilities.add(Masteries.onKey(player, false));
        ActiveRace race = Races.of(player);
        if (race != null) {
            Races.powers(player).abilities(race.race()).forEach(unlock -> abilities.add(unlock.ability()));
        }
        abilities.stream().filter(ability -> ability != null && !ability.name().equals(except)).forEach(ability -> player.getCooldowns().removeCooldown(group(ability)));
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
