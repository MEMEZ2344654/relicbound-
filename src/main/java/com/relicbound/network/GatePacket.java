package com.relicbound.network;

import com.relicbound.dungeon.ClientDungeon;
import com.relicbound.dungeon.DungeonStatus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Opens the screen of a dungeon gate. */
public record GatePacket(ClientDungeon.Gate gate) {
    public static final StreamCodec<RegistryFriendlyByteBuf, GatePacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeBlockPos(packet.gate.pos());
            FriendlyByteBuf.writeNullable(buffer, packet.gate.open(), DungeonStatus.STREAM_CODEC);
            buffer.writeVarInt(packet.gate.players());
        },
        buffer -> new GatePacket(new ClientDungeon.Gate(buffer.readBlockPos(), FriendlyByteBuf.readNullable(buffer, DungeonStatus.STREAM_CODEC), buffer.readVarInt())));

    void handle(CustomPayloadEvent.Context context) {
        ClientDungeon.showGate(this.gate);
    }
}
