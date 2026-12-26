package com.relicbound.network;

import com.relicbound.quest.ClientQuests;
import com.relicbound.quest.QuestLog;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Tells a client about its own player's quests. */
public record QuestLogPacket(QuestLog log) {
    public static final StreamCodec<RegistryFriendlyByteBuf, QuestLogPacket> STREAM_CODEC = QuestLog.STREAM_CODEC.map(QuestLogPacket::new, QuestLogPacket::log);

    void handle(CustomPayloadEvent.Context context) {
        ClientQuests.receive(this.log);
    }
}
