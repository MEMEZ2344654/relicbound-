package com.relicbound.network;

import com.relicbound.progression.ClientProgress;
import com.relicbound.progression.PlayerProgress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Tells a client about its own player's progress. */
public record ProgressPacket(PlayerProgress progress, int gainedXp, boolean levelUp) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ProgressPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            PlayerProgress.STREAM_CODEC.encode(buffer, packet.progress);
            buffer.writeVarInt(packet.gainedXp);
            buffer.writeBoolean(packet.levelUp);
        },
        buffer -> new ProgressPacket(PlayerProgress.STREAM_CODEC.decode(buffer), buffer.readVarInt(), buffer.readBoolean()));

    void handle(CustomPayloadEvent.Context context) {
        ClientProgress.receive(this.progress, this.gainedXp, this.levelUp);
    }
}
