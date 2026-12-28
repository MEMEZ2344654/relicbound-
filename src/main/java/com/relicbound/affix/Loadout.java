package com.relicbound.affix;

import com.relicbound.artifact.Artifacts;
import com.relicbound.mastery.Masteries;
import com.relicbound.progression.Progression;
import com.relicbound.race.Races;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.GearCategory;
import com.relicbound.rarity.RolledGear;
import com.relicbound.skill.Skills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything that counts for someone right now.
 *
 * @param gear  worn armor and the held item
 * @param rolls affixes of that gear, plus what a player's stats, skills and artifacts give
 */
public record Loadout(List<RolledGear> gear, List<AffixRoll> rolls) {
    /** @param held the item to count as held. For an arrow this is the bow that shot it. */
    public static Loadout of(LivingEntity entity, @Nullable ItemStack held) {
        List<RolledGear> gear = Gear.active(entity, held);
        List<AffixRoll> rolls = new ArrayList<>();
        gear.forEach(item -> rolls.addAll(item.affixes()));
        if (entity instanceof ServerPlayer player) {
            rolls.addAll(Skills.rolls(Progression.get(player), held == null ? null : GearCategory.of(held)));
            rolls.addAll(Artifacts.rolls(player));
            rolls.addAll(Masteries.rolls(player, held));
            rolls.addAll(Races.rolls(player, held == null ? null : GearCategory.of(held)));
        }
        return new Loadout(gear, rolls);
    }

    public float total(Affix affix) {
        float total = 0.0F;
        for (AffixRoll roll : this.rolls) {
            if (roll.affix() == affix) {
                total += roll.value();
            }
        }
        return total;
    }

    public boolean has(Affix affix) {
        return this.rolls.stream().anyMatch(roll -> roll.affix() == affix);
    }
}
