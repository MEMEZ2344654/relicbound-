package com.relicbound.network;

import com.relicbound.Relicbound;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.Channel.VersionTest;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/** The mod's network channel. Client and server refuse to connect if their protocol versions differ. */
public final class ModNetwork {
    /** Raise this whenever a packet is added, removed or changed. */
    private static final int PROTOCOL_VERSION = 15;

    private static final SimpleChannel CHANNEL = ChannelBuilder
        .named(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "main"))
        .networkProtocolVersion(PROTOCOL_VERSION)
        .clientAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
        .serverAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
        .simpleChannel()
            .play()
                .serverbound()
                    .addMain(ArmorBenchPacket.class, ArmorBenchPacket.STREAM_CODEC, ArmorBenchPacket::handle)
                    .addMain(UseAbilityPacket.class, UseAbilityPacket.STREAM_CODEC, UseAbilityPacket::handle)
                    .addMain(SpendPointsPacket.class, SpendPointsPacket.STREAM_CODEC, SpendPointsPacket::handle)
                    .addMain(EnterDungeonPacket.class, EnterDungeonPacket.STREAM_CODEC, EnterDungeonPacket::handle)
                    .addMain(OpenArtifactsPacket.class, OpenArtifactsPacket.STREAM_CODEC, OpenArtifactsPacket::handle)
                    .addMain(NpcActionPacket.class, NpcActionPacket.STREAM_CODEC, NpcActionPacket::handle)
                    .addMain(JournalActionPacket.class, JournalActionPacket.STREAM_CODEC, JournalActionPacket::handle)
                    .addMain(RaceActionPacket.class, RaceActionPacket.STREAM_CODEC, RaceActionPacket::handle)
                    .addMain(RaceTreePacket.class, RaceTreePacket.STREAM_CODEC, RaceTreePacket::handle)
                .clientbound()
                    .addMain(ProgressPacket.class, ProgressPacket.STREAM_CODEC, ProgressPacket::handle)
                    .addMain(OreSensePacket.class, OreSensePacket.STREAM_CODEC, OreSensePacket::handle)
                    .addMain(DungeonStatusPacket.class, DungeonStatusPacket.STREAM_CODEC, DungeonStatusPacket::handle)
                    .addMain(GatePacket.class, GatePacket.STREAM_CODEC, GatePacket::handle)
                    .addMain(ArtifactsPacket.class, ArtifactsPacket.STREAM_CODEC, ArtifactsPacket::handle)
                    .addMain(NpcPacket.class, NpcPacket.STREAM_CODEC, NpcPacket::handle)
                    .addMain(QuestLogPacket.class, QuestLogPacket.STREAM_CODEC, QuestLogPacket::handle)
                    .addMain(JournalPacket.class, JournalPacket.STREAM_CODEC, JournalPacket::handle)
                    .addMain(RacePacket.class, RacePacket.STREAM_CODEC, RacePacket::handle)
                    .addMain(RaceMenuPacket.class, RaceMenuPacket.STREAM_CODEC, RaceMenuPacket::handle)
                    .addMain(RaceRequirementsPacket.class, RaceRequirementsPacket.STREAM_CODEC, RaceRequirementsPacket::handle)
                    .addMain(RaceFlightPacket.class, RaceFlightPacket.STREAM_CODEC, RaceFlightPacket::handle)
                    .addMain(BeastFormPacket.class, BeastFormPacket.STREAM_CODEC, BeastFormPacket::handle)
                    .addMain(StaminaPacket.class, StaminaPacket.STREAM_CODEC, StaminaPacket::handle)
                    .addMain(RacePowersPacket.class, RacePowersPacket.STREAM_CODEC, RacePowersPacket::handle)
                    .addMain(FallenPacket.class, FallenPacket.STREAM_CODEC, FallenPacket::handle)
                    .addMain(MasteryPacket.class, MasteryPacket.STREAM_CODEC, MasteryPacket::handle)
        .build();

    private ModNetwork() {
    }

    /** Loads this class, which creates the channel. */
    public static void register() {
    }

    public static void sendToServer(Object packet) {
        CHANNEL.send(packet, PacketDistributor.SERVER.noArg());
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(packet, PacketDistributor.PLAYER.with(player));
    }
}
