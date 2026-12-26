package com.relicbound.network;

import com.relicbound.npc.ClientNpc;
import com.relicbound.npc.NpcView;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Shows what an NPC says and offers. */
public record NpcPacket(NpcView view) {
    public static final StreamCodec<RegistryFriendlyByteBuf, NpcPacket> STREAM_CODEC = NpcView.STREAM_CODEC.map(NpcPacket::new, NpcPacket::view);

    void handle(CustomPayloadEvent.Context context) {
        ClientNpc.receive(this.view);
    }
}
