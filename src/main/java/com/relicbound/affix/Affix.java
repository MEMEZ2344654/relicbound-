package com.relicbound.affix;

import com.relicbound.rarity.GearCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

import java.util.Locale;
import java.util.Set;

/**
 * One thing that can be rolled onto gear. Subclasses override the moments they care about. Everything runs on the server.
 * Percentages are fractions, so 0.05 is 5%.
 */
public class Affix {
    /** What an affix is, which decides how many an item gets and where its tooltip lists it. */
    public enum Type {
        ATTRIBUTE(ChatFormatting.BLUE),
        STAT(ChatFormatting.BLUE),
        BONUS(ChatFormatting.DARK_AQUA),
        PERK(ChatFormatting.GREEN),
        EFFECT(ChatFormatting.LIGHT_PURPLE),
        ABILITY(ChatFormatting.GOLD),
        CURSE(ChatFormatting.RED);

        private final ChatFormatting color;

        Type(ChatFormatting color) {
            this.color = color;
        }

        public ChatFormatting color() {
            return this.color;
        }

        /** Attributes and stats are drawn from the same pool. */
        public boolean isStat() {
            return this == ATTRIBUTE || this == STAT;
        }
    }

    private final String name;
    private final Type type;
    private final Set<GearCategory> categories;
    private final float min;
    private final float max;
    private final boolean percent;

    protected Affix(String name, Type type, Set<GearCategory> categories, float min, float max, boolean percent) {
        this.name = name;
        this.type = type;
        this.categories = categories;
        this.min = min;
        this.max = max;
        this.percent = percent;
    }

    public final String name() {
        return this.name;
    }

    public final Type type() {
        return this.type;
    }

    public final boolean fits(GearCategory category) {
        return this.categories.contains(category);
    }

    /** False for affixes that are simply there or not, such as perks. */
    public final boolean hasValue() {
        return this.max != 0.0F;
    }

    /**
     * Value for a roll.
     *
     * @param quality from 0 for the worst roll to 1 for the best
     * @param power   the rarity's multiplier
     */
    public final float valueAt(float quality, float power) {
        return Mth.lerp(quality, this.min, this.max) * power;
    }

    public final String format(float value) {
        String number = String.format(Locale.ROOT, "%.1f", Math.abs(this.percent ? value * 100.0F : value));
        return (number.endsWith(".0") ? number.substring(0, number.length() - 2) : number) + (this.percent ? "%" : "");
    }

    public MutableComponent describe(float value) {
        return Component.translatable("affix.relicbound." + this.name, this.format(value));
    }

    /** Extra damage dealt, as a fraction. */
    public float damageBonus(Hit hit, float value) {
        return 0.0F;
    }

    /** Damage taken off, as a fraction. */
    public float damageReduction(Hit hit, float value) {
        return 0.0F;
    }

    /** After the owner damaged someone. */
    public void onHit(Hit hit, float value, float damage) {
    }

    /** After the owner was damaged by someone. */
    public void onHurt(Hit hit, float value) {
    }

    /** Four times per second while a player wears or holds the item. */
    public void tick(ServerPlayer player, float value) {
    }
}
