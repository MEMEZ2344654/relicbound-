package com.relicbound.network;

import com.relicbound.Relicbound;
import net.minecraft.resources.Identifier;
import net.minecraftforge.network.Channel.VersionTest;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/** The mod's network channel. Client and server refuse to connect if their protocol versions differ. */
public final class ModNetwork {
    /** Raise this whenever a packet is added, removed or changed. */
    private static final int PROTOCOL_VERSION = 1;

    private static final SimpleChannel CHANNEL = ChannelBuilder
        .named(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "main"))
        .networkProtocolVersion(PROTOCOL_VERSION)
        .clientAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
        .serverAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
        .simpleChannel()
            .play()
                .serverbound()
                    .addMain(ArmorBenchPacket.class, ArmorBenchPacket.STREAM_CODEC, ArmorBenchPacket::handle)
                    .addMain(UseArmorAbilityPacket.class, UseArmorAbilityPacket.STREAM_CODEC, UseArmorAbilityPacket::handle)
        .build();

    private ModNetwork() {
    }

    /** Loads this class, which creates the channel. */
    public static void register() {
    }

    public static void sendToServer(Object packet) {
        CHANNEL.send(packet, PacketDistributor.SERVER.noArg());
    }
}
