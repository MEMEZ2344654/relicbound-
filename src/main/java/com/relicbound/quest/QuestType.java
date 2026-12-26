package com.relicbound.quest;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/** What a quest asks for. */
public enum QuestType implements StringRepresentable {
    /** Defeat mobs. The target is an entity type, or a tag of them with {@code #} in front. */
    SLAY,
    /** Bring items. The target is an item, or a tag of them with {@code #} in front. */
    GATHER,
    /** Conquer a dungeon. The target is the dungeon's name, or {@code any}. */
    DUNGEON,
    /** Carry a parcel to someone else. The target is their profession. */
    DELIVER;

    public static final Codec<QuestType> CODEC = StringRepresentable.fromEnum(QuestType::values);

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
