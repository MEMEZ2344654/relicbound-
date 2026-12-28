package com.relicbound.network;

import com.relicbound.progression.ClientProgress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Lets a client show ores through walls for a while. */
public record OreSensePacket(int ticks) {
    public static final StreamCodec<RegistryFriendlyByteBuf, OreSensePacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> buffer.writeVarInt(packet.ticks), buffer -> new OreSensePacket(buffer.readVarInt()));

    void handle(CustomPayloadEvent.Context context) {
        ClientProgress.startOreSense(this.ticks);
    }
}
