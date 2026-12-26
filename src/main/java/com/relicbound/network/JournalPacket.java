package com.relicbound.network;

import com.relicbound.village.ClientVillages;
import com.relicbound.village.VillageInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.List;

/** Opens the journal with everything the player knows about villages. */
public record JournalPacket(List<VillageInfo> villages) {
    public static final StreamCodec<RegistryFriendlyByteBuf, JournalPacket> STREAM_CODEC =
        VillageInfo.STREAM_CODEC.apply(ByteBufCodecs.list()).map(JournalPacket::new, JournalPacket::villages);

    void handle(CustomPayloadEvent.Context context) {
        ClientVillages.receive(this.villages);
    }
}
