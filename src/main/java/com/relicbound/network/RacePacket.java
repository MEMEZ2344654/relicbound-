package com.relicbound.network;

import com.relicbound.race.ClientRaces;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraftforge.event.network.CustomPayloadEvent;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/** Sent to everyone: which race a player has, so that all can see it. */
public record RacePacket(UUID player, @Nullable Identifier race, int stage, String element) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RacePacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeUUID(packet.player);
            buffer.writeNullable(packet.race, (out, id) -> out.writeIdentifier(id));
            buffer.writeVarInt(packet.stage);
            buffer.writeUtf(packet.element);
        },
        buffer -> new RacePacket(buffer.readUUID(), buffer.readNullable(in -> in.readIdentifier()), buffer.readVarInt(), buffer.readUtf()));

    void handle(CustomPayloadEvent.Context context) {
        ClientRaces.receive(this.player, this.race, this.stage, this.element);
    }
}
