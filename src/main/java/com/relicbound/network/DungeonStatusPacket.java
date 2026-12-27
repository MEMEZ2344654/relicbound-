package com.relicbound.network;

import com.relicbound.dungeon.ClientDungeon;
import com.relicbound.dungeon.DungeonStatus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;
import org.jspecify.annotations.Nullable;

/** Tells a client about the dungeon its player is in, or null after leaving. */
public record DungeonStatusPacket(@Nullable DungeonStatus status) {
    public static final StreamCodec<RegistryFriendlyByteBuf, DungeonStatusPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> FriendlyByteBuf.writeNullable(buffer, packet.status, DungeonStatus.STREAM_CODEC),
        buffer -> new DungeonStatusPacket(FriendlyByteBuf.readNullable(buffer, DungeonStatus.STREAM_CODEC)));

    void handle(CustomPayloadEvent.Context context) {
        ClientDungeon.receive(this.status);
    }
}
