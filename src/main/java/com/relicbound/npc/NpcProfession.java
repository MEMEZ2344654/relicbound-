package com.relicbound.npc;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/** What an NPC does for a living. It decides about their shop, their quests and how they behave in a fight. */
public enum NpcProfession implements StringRepresentable {
    STEWARD(0xE8C070),
    MERCHANT(0xC78BFF),
    FARMER(0xA8D86A),
    BLACKSMITH(0xFF9A4A),
    HUNTER(0x7FD0A0),
    GUARD(0x9AB4D8),
    SAGE(0x7FB8FF),
    /** Travels from place to place and belongs to no village. */
    WANDERER(0xF0E0A0);

    public static final Codec<NpcProfession> CODEC = StringRepresentable.fromEnum(NpcProfession::values);

    private final int color;

    NpcProfession(int color) {
        this.color = color;
    }

    public int color() {
        return this.color;
    }

    public boolean hasShop() {
        return this != STEWARD && this != GUARD;
    }

    public boolean isFighter() {
        return this == GUARD || this == HUNTER;
    }

    public Component displayName() {
        return Component.translatable("profession.relicbound." + this.getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
