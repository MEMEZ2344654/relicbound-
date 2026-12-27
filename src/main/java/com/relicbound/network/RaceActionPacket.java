package com.relicbound.network;

import com.relicbound.race.Races;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * What a player does in the race menus. The server checks everything again.
 *
 * @param race    only used for {@link Action#CHOOSE}
 * @param element the variant of the race, or empty. Only used for {@link Action#CHOOSE}
 */
public record RaceActionPacket(Action action, String race, String element) {
    public enum Action {
        CHOOSE,
        EVOLVE,
        /** Asks how far the player is with the next evolution. */
        REQUIREMENTS,
        OPEN_MENU
    }

    private static final int MAX_LENGTH = 200;

    public static final StreamCodec<RegistryFriendlyByteBuf, RaceActionPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeEnum(packet.action);
            buffer.writeUtf(packet.race, MAX_LENGTH);
            buffer.writeUtf(packet.element, MAX_LENGTH);
        },
        buffer -> new RaceActionPacket(buffer.readEnum(Action.class), buffer.readUtf(MAX_LENGTH), buffer.readUtf(MAX_LENGTH)));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        switch (this.action) {
            case CHOOSE -> {
                Identifier id = Identifier.tryParse(this.race);
                if (id == null || !Races.choose(player, id, this.element)) {
                    // Shows the client what is really possible.
                    if (Races.isUndecided(player)) {
                        Races.openMenu(player);
                    }
                }
            }
            case EVOLVE -> {
                if (!Races.evolve(player)) {
                    Races.sendRequirements(player);
                }
            }
            case REQUIREMENTS -> Races.sendRequirements(player);
            case OPEN_MENU -> {
                if (Races.isUndecided(player)) {
                    Races.openMenu(player);
                }
            }
        }
    }
}
