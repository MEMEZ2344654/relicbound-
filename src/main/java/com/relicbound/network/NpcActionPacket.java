package com.relicbound.network;

import com.relicbound.npc.NpcTalk;
import com.relicbound.npc.VillageNpc;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * What a player chose in a conversation.
 *
 * @param argument the id of a quest, or empty
 */
public record NpcActionPacket(int entity, NpcTalk.Action action, String argument) {
    private static final int MAX_LENGTH = 200;

    public static final StreamCodec<RegistryFriendlyByteBuf, NpcActionPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeVarInt(packet.entity);
            buffer.writeEnum(packet.action);
            buffer.writeUtf(packet.argument, MAX_LENGTH);
        },
        buffer -> new NpcActionPacket(buffer.readVarInt(), buffer.readEnum(NpcTalk.Action.class), buffer.readUtf(MAX_LENGTH)));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player != null && player.level().getEntity(this.entity) instanceof VillageNpc npc) {
            NpcTalk.act(player, npc, this.action, this.argument);
        }
    }
}
