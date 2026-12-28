package com.relicbound.village;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/** Things that happen in villages from time to time. */
public enum VillageEventType implements StringRepresentable {
    /** Monsters attack in waves. */
    RAID(3, 0xFF6B6B),
    /** Cheap shops and fireworks. */
    FESTIVAL(2, 0xFFC24A),
    /** A star comes down near the village, and monsters gather around it. */
    FALLEN_STAR(2, 0x9AD8FF);

    private final int weight;
    private final int color;

    VillageEventType(int weight, int color) {
        this.weight = weight;
        this.color = color;
    }

    int weight() {
        return this.weight;
    }

    public int color() {
        return this.color;
    }

    public Component displayName() {
        return Component.translatable("village_event.relicbound." + this.getSerializedName()).withColor(this.color);
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
