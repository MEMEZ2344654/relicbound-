package com.relicbound.dungeon;

import com.mojang.serialization.Codec;
import com.relicbound.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;

import java.util.Locale;

/** How hard a dungeon is. Each difficulty has its own key and is unlocked by beating the one before it. */
public enum DungeonDifficulty implements StringRepresentable {
    //     levels rooms waves health damage lives xp    color
    NORMAL(0, 8, 2, 1.0F, 1.0F, 5, 200, 0x8FE08A),
    HEROIC(12, 11, 3, 2.0F, 1.4F, 4, 450, 0x5AA9FF),
    NIGHTMARE(25, 14, 3, 3.5F, 2.0F, 3, 900, 0xFF4B6E);

    public static final Codec<DungeonDifficulty> CODEC = StringRepresentable.fromEnum(DungeonDifficulty::values);

    private final int extraLevels;
    private final int rooms;
    private final int waves;
    private final float health;
    private final float damage;
    private final int lives;
    private final int completionXp;
    private final int color;

    DungeonDifficulty(int extraLevels, int rooms, int waves, float health, float damage, int lives, int completionXp, int color) {
        this.extraLevels = extraLevels;
        this.rooms = rooms;
        this.waves = waves;
        this.health = health;
        this.damage = damage;
        this.lives = lives;
        this.completionXp = completionXp;
        this.color = color;
    }

    /** Player levels needed on top of what the dungeon itself needs. */
    public int extraLevels() {
        return this.extraLevels;
    }

    /** Rooms on the map, not counting the boss room and secret rooms. */
    public int rooms() {
        return this.rooms;
    }

    /** Waves of mobs in every fight. */
    public int waves() {
        return this.waves;
    }

    public float health() {
        return this.health;
    }

    public float damage() {
        return this.damage;
    }

    /** How often a group may fall before the dungeon throws everyone out. */
    public int lives() {
        return this.lives;
    }

    public int completionXp() {
        return this.completionXp;
    }

    public int color() {
        return this.color;
    }

    public Item key() {
        return switch (this) {
            case NORMAL -> ModItems.RUSTED_KEY.get();
            case HEROIC -> ModItems.RUNED_KEY.get();
            case NIGHTMARE -> ModItems.NIGHTMARE_KEY.get();
        };
    }

    public Component displayName() {
        return Component.translatable("dungeon_difficulty.relicbound." + this.getSerializedName()).withColor(this.color);
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
