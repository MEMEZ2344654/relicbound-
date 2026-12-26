package com.relicbound.network;

import com.relicbound.artifact.ClientArtifacts;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.List;

/** Tells a client which artifacts its own player wears, and how many souls the Grave Lantern holds. */
public record ArtifactsPacket(List<ItemStack> worn, int souls) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ArtifactsPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(buffer, packet.worn);
            buffer.writeVarInt(packet.souls);
        },
        buffer -> new ArtifactsPacket(ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(buffer), buffer.readVarInt()));

    void handle(CustomPayloadEvent.Context context) {
        ClientArtifacts.receive(this.worn, this.souls);
    }
}
