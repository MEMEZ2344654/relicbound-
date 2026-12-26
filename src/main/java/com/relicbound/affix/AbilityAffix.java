package com.relicbound.affix;

import com.relicbound.ability.Ability;
import com.relicbound.rarity.GearCategory;
import com.relicbound.rarity.RolledGear;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/** Gives a held item an active ability. */
public final class AbilityAffix extends Affix {
    private final Ability ability;

    AbilityAffix(Set<GearCategory> categories, Ability ability) {
        super(ability.name(), Type.ABILITY, categories, 0.0F, 0.0F, false);
        this.ability = ability;
    }

    public Ability ability() {
        return this.ability;
    }

    @Override
    public MutableComponent describe(float value) {
        return this.ability.displayName().copy().append(": ").append(this.ability.description());
    }

    /** The ability on an item, or null if it has none that can be used. */
    public static @Nullable Ability find(@Nullable RolledGear gear) {
        if (gear != null && !gear.dormant()) {
            for (AffixRoll roll : gear.affixes()) {
                if (roll.affix() instanceof AbilityAffix affix) {
                    return affix.ability;
                }
            }
        }
        return null;
    }
}
