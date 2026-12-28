package com.relicbound.network;

import com.relicbound.soul.ClientFallen;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.List;
import java.util.UUID;

/** Tells a player who is down close to them. Empty once nobody is anymore. */
public record FallenPacket(List<Fallen> fallen) {
    /**
     * @param left     ticks until they die
     * @param progress how far others have helped them up, from 0 to 1
     * @param gift     only for oneself: what one's race does about it
     * @param item     only for oneself: what one carries that could help
     */
    public record Fallen(UUID id, Component name, Vec3 place, int left, int total, float progress, Component gift, Component item) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Fallen> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, Fallen::id, ComponentSerialization.STREAM_CODEC, Fallen::name, Vec3.STREAM_CODEC, Fallen::place, ByteBufCodecs.VAR_INT, Fallen::left,
            ByteBufCodecs.VAR_INT, Fallen::total, ByteBufCodecs.FLOAT, Fallen::progress, ComponentSerialization.STREAM_CODEC, Fallen::gift, ComponentSerialization.STREAM_CODEC, Fallen::item, Fallen::new);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, FallenPacket> STREAM_CODEC = StreamCodec.composite(
        Fallen.STREAM_CODEC.apply(ByteBufCodecs.list()), FallenPacket::fallen, FallenPacket::new);

    void handle(CustomPayloadEvent.Context context) {
        ClientFallen.receive(this.fallen);
    }
}
