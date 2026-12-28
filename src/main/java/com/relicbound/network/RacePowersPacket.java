package com.relicbound.network;

import com.relicbound.race.ClientRaces;
import com.relicbound.race.RacePowers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Tells a player what they have learned from the tree of their race. */
public record RacePowersPacket(RacePowers powers) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RacePowersPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> RacePowers.STREAM_CODEC.encode(buffer, packet.powers), buffer -> new RacePowersPacket(RacePowers.STREAM_CODEC.decode(buffer)));

    void handle(CustomPayloadEvent.Context context) {
        ClientRaces.receivePowers(this.powers);
    }
}
