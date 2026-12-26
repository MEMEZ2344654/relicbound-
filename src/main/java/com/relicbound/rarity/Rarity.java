package com.relicbound.rarity;

import com.mojang.serialization.Codec;
import com.relicbound.Relicbound;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/**
 * The nine rarity tiers. The first six go from weakest to strongest. Cursed, Fortune and Gold stand beside them, each with
 * a theme. What makes each tier unique is in {@link RarityTraits}.
 */
public enum Rarity implements StringRepresentable {
    //        color     rank power  stats bonus perks effects abilityChance level crafted loot requiredLevel
    COMMON(0xC8CCD4, 0, 1.0F, 1, 0, 0, 0, 0.0F, 0, 45.0, 34.0, 1),
    UNCOMMON(0x5FD35F, 1, 1.15F, 2, 0, 0, 0, 0.0F, 0, 32.0, 30.0, 1),
    RARE(0x4C9BFF, 2, 1.3F, 2, 1, 0, 0, 0.0F, 0, 15.0, 19.0, 5),
    EPIC(0xB45CFF, 3, 1.5F, 3, 1, 1, 0, 0.35F, 1, 5.0, 9.0, 12),
    LEGENDARY(0xFF9A2E, 4, 1.75F, 3, 1, 1, 1, 0.6F, 3, 1.2, 3.5, 20),
    MYTHIC(0xFF4B6E, 5, 2.1F, 4, 1, 2, 1, 1.0F, 5, 0.15, 0.8, 30),
    CURSED(0xD02A45, 3, 2.3F, 4, 1, 1, 1, 0.5F, 4, 1.0, 2.0, 16),
    FORTUNE(0x2FE0B5, 3, 1.4F, 3, 1, 1, 0, 0.35F, 2, 0.4, 1.0, 12),
    GOLD(0xFFD83D, 3, 1.4F, 3, 1, 1, 0, 0.35F, 2, 0.4, 1.0, 12);

    public static final Codec<Rarity> CODEC = StringRepresentable.fromEnum(Rarity::values);
    public static final StreamCodec<ByteBuf, Rarity> STREAM_CODEC = ByteBufCodecs.idMapper(index -> values()[Math.floorMod(index, values().length)], Rarity::ordinal);

    private final int color;
    private final int rank;
    private final float power;
    private final int stats;
    private final int bonuses;
    private final int perks;
    private final int effects;
    private final float abilityChance;
    private final int abilityLevel;
    private final double craftedWeight;
    private final double lootWeight;
    private final int requiredLevel;

    Rarity(int color, int rank, float power, int stats, int bonuses, int perks, int effects, float abilityChance, int abilityLevel,
           double craftedWeight, double lootWeight, int requiredLevel) {
        this.color = color;
        this.rank = rank;
        this.power = power;
        this.stats = stats;
        this.bonuses = bonuses;
        this.perks = perks;
        this.effects = effects;
        this.abilityChance = abilityChance;
        this.abilityLevel = abilityLevel;
        this.craftedWeight = craftedWeight;
        this.lootWeight = lootWeight;
        this.requiredLevel = requiredLevel;
    }

    public int color() {
        return this.color;
    }

    /** From 0 to 5. Used to compare tiers and to let luck favor better ones. */
    public int rank() {
        return this.rank;
    }

    /** Multiplies every rolled value. */
    public float power() {
        return this.power;
    }

    public int stats() {
        return this.stats;
    }

    public int bonuses() {
        return this.bonuses;
    }

    public int perks() {
        return this.perks;
    }

    public int effects() {
        return this.effects;
    }

    public float abilityChance() {
        return this.abilityChance;
    }

    public int abilityLevel() {
        return this.abilityLevel;
    }

    /** Default chance on crafted gear, relative to the other tiers. Servers can change it. */
    public double craftedWeight() {
        return this.craftedWeight;
    }

    /** Default chance on found gear, relative to the other tiers. Servers can change it. */
    public double lootWeight() {
        return this.lootWeight;
    }

    /** Player level needed to use gear of this rarity. */
    public int requiredLevel() {
        return this.requiredLevel;
    }

    public MutableComponent displayName() {
        return Component.translatable("rarity.relicbound." + this.getSerializedName()).withColor(this.color);
    }

    public Component traitDescription() {
        return Component.translatable("rarity.relicbound." + this.getSerializedName() + ".trait");
    }

    /** Names the tooltip background and frame textures. */
    public Identifier tooltipStyle() {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, this.getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
