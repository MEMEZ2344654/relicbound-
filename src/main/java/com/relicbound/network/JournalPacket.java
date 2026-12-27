package com.relicbound.network;

import com.relicbound.primordial.ClientPrimordials;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.village.ClientVillages;
import com.relicbound.village.VillageInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.List;

/** Opens the journal with everything the player knows about villages, and the primordial items they have found. */
public record JournalPacket(List<VillageInfo> villages, List<PrimordialElement> found) {
    public static final StreamCodec<RegistryFriendlyByteBuf, JournalPacket> STREAM_CODEC =
        StreamCodec.composite(VillageInfo.STREAM_CODEC.apply(ByteBufCodecs.list()), JournalPacket::villages,
            ByteBufCodecs.VAR_INT.map(index -> PrimordialElement.values()[index], PrimordialElement::ordinal).apply(ByteBufCodecs.list()), JournalPacket::found, JournalPacket::new);

    void handle(CustomPayloadEvent.Context context) {
        ClientPrimordials.receive(this.found);
        ClientVillages.receive(this.villages);
    }
}
