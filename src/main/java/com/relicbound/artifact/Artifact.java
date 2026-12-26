package com.relicbound.artifact;

import com.relicbound.ability.Ability;
import com.relicbound.affix.Affix;
import com.relicbound.affix.AffixRoll;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * An ancient artifact: passive powers and an active ability, paid for with a curse.
 *
 * @param powers what it gives at level 1
 * @param curses what it costs. Listed values are for an artifact that was never tempered
 */
public record Artifact(String name, int color, Ability ability, List<Effect> powers, List<Effect> curses) {
    /** An affix with its value. Affixes are the same building blocks that random gear uses. */
    public record Effect(Affix affix, float value) {
        AffixRoll scaled(float factor) {
            return new AffixRoll(this.affix.name(), this.affix.hasValue() ? this.value * factor : this.value);
        }
    }

    public List<AffixRoll> powers(ArtifactState state) {
        return this.powers.stream().map(effect -> effect.scaled(state.power())).toList();
    }

    public List<AffixRoll> curses(ArtifactState state) {
        return this.curses.stream().map(effect -> effect.scaled(state.curse())).toList();
    }

    public Component lore() {
        return Component.translatable("item.relicbound." + this.name + ".lore");
    }
}
