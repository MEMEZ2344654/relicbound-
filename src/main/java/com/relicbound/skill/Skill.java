package com.relicbound.skill;

import com.relicbound.ability.Ability;
import com.relicbound.affix.Affix;
import com.relicbound.affix.AffixRoll;
import com.relicbound.rarity.GearCategory;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * One skill in a tree. A skill can do three things: give affixes like gear does, raise attributes, and unlock an ability.
 *
 * @param column     position in the tree, from 0 to 2
 * @param row        position in the tree, from 0 at the bottom to 3 at the top
 * @param cost       price in skill points
 * @param requires   names of the skills leading here. Knowing one of them is enough
 * @param icon       shown in the tree unless the skill has an ability, which has its own icon
 * @param ability    ability it unlocks, or null
 */
public record Skill(
    String name,
    SkillTree tree,
    int column,
    int row,
    int cost,
    List<String> requires,
    Item icon,
    List<Effect> effects,
    List<AttributeBonus> attributes,
    @Nullable Ability ability
) {
    public static final int TOP_ROW = 3;

    /**
     * An affix the player has without gear.
     *
     * @param weapon only counts while attacking with this kind of weapon. Null counts always
     */
    public record Effect(Affix affix, float value, @Nullable GearCategory weapon) {
        public AffixRoll roll() {
            return new AffixRoll(this.affix.name(), this.value);
        }
    }

    public record AttributeBonus(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
    }

    public boolean isMastery() {
        return this.row == TOP_ROW;
    }

    public Component displayName() {
        return this.ability != null ? this.ability.displayName() : Component.translatable("skill.relicbound." + this.name);
    }

    public Component description() {
        return this.ability != null ? this.ability.description() : Component.translatable("skill.relicbound." + this.name + ".description");
    }
}
