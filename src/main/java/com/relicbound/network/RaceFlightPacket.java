package com.relicbound.network;

import com.relicbound.race.ClientRaces;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** How much longer the player's wings carry them, in ticks. */
public record RaceFlightPacket(int energy, int max) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RaceFlightPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, RaceFlightPacket::energy,
        ByteBufCodecs.VAR_INT, RaceFlightPacket::max,
        RaceFlightPacket::new);

    void handle(CustomPayloadEvent.Context context) {
        ClientRaces.receiveFlight(this.energy, this.max);
    }
}
