package com.relicbound.network;

import com.relicbound.race.Races;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * Asks the server to learn something from the tree of the player's race, or to put an ability on a key. The server checks
 * everything again.
 *
 * @param name what to learn, or the name of the ability
 * @param key  number of the key, or -1 for learning
 */
public record RaceTreePacket(String name, int key) {
    private static final int MAX_LENGTH = 200;

    public static final StreamCodec<RegistryFriendlyByteBuf, RaceTreePacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> buffer.writeUtf(packet.name, MAX_LENGTH).writeByte(packet.key), buffer -> new RaceTreePacket(buffer.readUtf(MAX_LENGTH), buffer.readByte()));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (this.key < 0) {
            Races.learn(player, this.name);
        } else {
            Races.setKey(player, this.name, this.key);
        }
    }
}
