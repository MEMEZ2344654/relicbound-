package com.relicbound.network;

import com.relicbound.race.ClientRaces;
import com.relicbound.race.Requirements;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.List;

/**
 * Opens the race selection.
 *
 * @param required whether the player can not do anything before choosing
 */
public record RaceMenuPacket(boolean required, List<ClientRaces.Choice> choices) {
    private static final StreamCodec<RegistryFriendlyByteBuf, ClientRaces.Choice> CHOICE = StreamCodec.composite(
        Identifier.STREAM_CODEC, ClientRaces.Choice::id, ByteBufCodecs.BOOL, ClientRaces.Choice::available,
        Requirements.Status.STREAM_CODEC.apply(ByteBufCodecs.list()), ClientRaces.Choice::unlock, ClientRaces.Choice::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, RaceMenuPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, RaceMenuPacket::required, CHOICE.apply(ByteBufCodecs.list()), RaceMenuPacket::choices, RaceMenuPacket::new);

    void handle(CustomPayloadEvent.Context context) {
        ClientRaces.receiveMenu(this.required, this.choices);
    }
}
