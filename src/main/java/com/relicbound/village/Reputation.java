package com.relicbound.village;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/** What a village thinks of a player. */
public enum Reputation {
    /** Guards attack on sight, and nobody talks. */
    HOSTILE(Integer.MIN_VALUE, -0.25F, 0xFF4A4A),
    WARY(-60, -0.15F, 0xFF9A5A),
    NEUTRAL(-10, 0.0F, 0xD5DCE8),
    FRIENDLY(40, 0.05F, 0x8FE08A),
    HONORED(140, 0.12F, 0x6FC8FF),
    EXALTED(320, 0.2F, 0xFFC24A);

    public static final int MIN = -200;
    public static final int MAX = 500;

    private final int from;
    private final float discount;
    private final int color;

    Reputation(int from, float discount, int color) {
        this.from = from;
        this.discount = discount;
        this.color = color;
    }

    public static Reputation of(int points) {
        Reputation found = HOSTILE;
        for (Reputation tier : values()) {
            if (points >= tier.from) {
                found = tier;
            }
        }
        return found;
    }

    /** Points at which the tier starts. */
    public int from() {
        return this == HOSTILE ? MIN : this.from;
    }

    /** Taken off shop prices. Negative for people the village does not like. */
    public float discount() {
        return this.discount;
    }

    public int color() {
        return this.color;
    }

    public boolean isAtLeast(Reputation other) {
        return this.ordinal() >= other.ordinal();
    }

    public Component displayName() {
        return Component.translatable("reputation.relicbound." + this.name().toLowerCase(Locale.ROOT)).withColor(this.color);
    }
}
