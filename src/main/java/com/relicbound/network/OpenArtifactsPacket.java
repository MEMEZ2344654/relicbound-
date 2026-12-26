package com.relicbound.network;

import com.relicbound.artifact.ArtifactPouch;
import com.relicbound.menu.ArtifactMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Asks the server to open the player's artifact inventory. */
public record OpenArtifactsPacket() {
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenArtifactsPacket> STREAM_CODEC =
        StreamCodec.ofMember((packet, buffer) -> {
        }, buffer -> new OpenArtifactsPacket());

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player != null && player.isAlive() && !player.isSpectator()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new ArtifactMenu(id, inventory, ArtifactPouch.of(player)),
                Component.translatable("gui.relicbound.artifacts")));
        }
    }
}
