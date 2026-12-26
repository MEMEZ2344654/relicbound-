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
 * @param join enter the dungeon that is already open, whatever the other values say
 */
public record EnterDungeonPacket(BlockPos gate, boolean join, DungeonType type, DungeonDifficulty difficulty) {
    public static final StreamCodec<RegistryFriendlyByteBuf, EnterDungeonPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeBlockPos(packet.gate);
            buffer.writeBoolean(packet.join);
            buffer.writeEnum(packet.type);
            buffer.writeEnum(packet.difficulty);
        },
        buffer -> new EnterDungeonPacket(buffer.readBlockPos(), buffer.readBoolean(), buffer.readEnum(DungeonType.class), buffer.readEnum(DungeonDifficulty.class)));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (this.join) {
            DungeonManager.join(player, this.gate);
        } else {
            DungeonManager.open(player, this.gate, this.type, this.difficulty);
        }
    }
}
