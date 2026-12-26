package com.relicbound.dungeon;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;

import java.util.Locale;

/** What players inside a dungeon see on their screen. */
public record DungeonStatus(DungeonType type, DungeonDifficulty difficulty, int lives, int brokenSeals, int seals, Goal goal) {
    public enum Goal {
        BREAK_SEALS,
        FIGHT,
        ENTER_BOSS_ROOM,
        DEFEAT_BOSS,
        TAKE_REWARD;

        public Component text() {
            return Component.translatable("gui.relicbound.dungeon.goal." + this.name().toLowerCase(Locale.ROOT));
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, DungeonStatus> STREAM_CODEC = StreamCodec.ofMember(
        (status, buffer) -> {
            buffer.writeEnum(status.type);
            buffer.writeEnum(status.difficulty);
            buffer.writeVarInt(status.lives);
            buffer.writeVarInt(status.brokenSeals);
            buffer.writeVarInt(status.seals);
            buffer.writeEnum(status.goal);
        },
        buffer -> new DungeonStatus(buffer.readEnum(DungeonType.class), buffer.readEnum(DungeonDifficulty.class), buffer.readVarInt(),
            buffer.readVarInt(), buffer.readVarInt(), buffer.readEnum(Goal.class)));
}
