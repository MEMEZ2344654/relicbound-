package com.relicbound.network;

import com.relicbound.dungeon.DungeonDifficulty;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.dungeon.DungeonType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * What a player chose at a dungeon gate. {@link DungeonManager} checks distance, level and key.
 *
 * @param type only matters for {@link Action#OPEN}, like {@code difficulty}
 */
public record EnterDungeonPacket(BlockPos gate, Action action, DungeonType type, DungeonDifficulty difficulty) {
    public enum Action {
        OPEN,
        /** Enters the dungeon that is already open. */
        JOIN,
        /** Gives up the dungeon that is open, if nobody is inside. */
        CLOSE
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, EnterDungeonPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeBlockPos(packet.gate);
            buffer.writeEnum(packet.action);
            buffer.writeEnum(packet.type);
            buffer.writeEnum(packet.difficulty);
        },
        buffer -> new EnterDungeonPacket(buffer.readBlockPos(), buffer.readEnum(Action.class), buffer.readEnum(DungeonType.class), buffer.readEnum(DungeonDifficulty.class)));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        switch (this.action) {
            case OPEN -> DungeonManager.open(player, this.gate, this.type, this.difficulty);
            case JOIN -> DungeonManager.join(player, this.gate);
            case CLOSE -> DungeonManager.giveUp(player, this.gate);
        }
    }
}
