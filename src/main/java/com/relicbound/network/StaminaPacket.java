package com.relicbound.network;

import com.relicbound.race.ClientRaces;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** How much stamina a player has. A maximum of 0 means that their race has none. */
public record StaminaPacket(int stamina, int max) {
    public static final StreamCodec<RegistryFriendlyByteBuf, StaminaPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, StaminaPacket::stamina, ByteBufCodecs.VAR_INT, StaminaPacket::max, StaminaPacket::new);

    void handle(CustomPayloadEvent.Context context) {
        ClientRaces.receiveStamina(this.stamina, this.max);
    }
}
