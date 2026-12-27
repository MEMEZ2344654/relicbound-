package com.relicbound.network;

import com.relicbound.primordial.Primordials;
import com.relicbound.quest.Quests;
import com.relicbound.village.SettlementManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Asks for the journal, or changes something in it. */
public record JournalActionPacket(Action action, String quest) {
    public enum Action {
        OPEN,
        /** Shows a quest on the screen, or hides it if it is shown already. */
        TRACK,
        ABANDON
    }

    private static final int MAX_LENGTH = 200;

    public static final StreamCodec<RegistryFriendlyByteBuf, JournalActionPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeEnum(packet.action);
            buffer.writeUtf(packet.quest, MAX_LENGTH);
        },
        buffer -> new JournalActionPacket(buffer.readEnum(Action.class), buffer.readUtf(MAX_LENGTH)));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        switch (this.action) {
            case OPEN -> ModNetwork.sendToPlayer(player, new JournalPacket(SettlementManager.knownTo(player), Primordials.foundBy(player)));
            case TRACK -> Quests.track(player, this.quest);
            case ABANDON -> Quests.abandon(player, this.quest);
        }
    }
}
