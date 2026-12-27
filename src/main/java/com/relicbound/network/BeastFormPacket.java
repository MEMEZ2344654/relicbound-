package com.relicbound.network;

import com.relicbound.race.ClientRaces;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.UUID;

/** Sent to everyone: the animal form a player is in. */
public record BeastFormPacket(UUID player, int form) {
    public static final StreamCodec<RegistryFriendlyByteBuf, BeastFormPacket> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, BeastFormPacket::player, ByteBufCodecs.VAR_INT, BeastFormPacket::form, BeastFormPacket::new);

    void handle(CustomPayloadEvent.Context context) {
        ClientRaces.receiveBeastForm(this.player, this.form);
    }
}
