package com.relicbound.network;

import com.relicbound.mastery.Masteries;
import com.relicbound.mastery.Mastery;
import com.relicbound.mastery.WeaponType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.Map;

/** Tells a player how well they handle each kind of weapon. */
public record MasteryPacket(Map<WeaponType, Mastery> masteries) {
    private static final StreamCodec<ByteBuf, Map<WeaponType, Mastery>> MAP_CODEC = ByteBufCodecs.fromCodec(Mastery.MAP_CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, MasteryPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> MAP_CODEC.encode(buffer, packet.masteries), buffer -> new MasteryPacket(MAP_CODEC.decode(buffer)));

    void handle(CustomPayloadEvent.Context context) {
        Masteries.receive(this.masteries);
    }
}
