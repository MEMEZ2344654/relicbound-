package com.relicbound.network;

import com.relicbound.armor.ArmorDesign;
import com.relicbound.menu.ArmorBenchMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Asks the server to use the armor bench the player has open. */
public record ArmorBenchPacket(int containerId, Action action, int setIndex, int mainColor, int accentColor, long emblem) {
    public enum Action {
        CRAFT,
        UPGRADE,
        CUSTOMIZE
    }

    private static final int COLOR_MASK = 0xFFFFFF;

    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorBenchPacket> STREAM_CODEC =
        StreamCodec.ofMember(ArmorBenchPacket::write, ArmorBenchPacket::read);

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeContainerId(this.containerId);
        buffer.writeEnum(this.action);
        buffer.writeVarInt(this.setIndex);
        buffer.writeInt(this.mainColor);
        buffer.writeInt(this.accentColor);
        buffer.writeLong(this.emblem);
    }

    private static ArmorBenchPacket read(RegistryFriendlyByteBuf buffer) {
        return new ArmorBenchPacket(buffer.readContainerId(), buffer.readEnum(Action.class), buffer.readVarInt(),
            buffer.readInt(), buffer.readInt(), buffer.readLong());
    }

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || player.isSpectator() || !(player.containerMenu instanceof ArmorBenchMenu menu)
            || menu.containerId != this.containerId || !menu.stillValid(player)) {
            return;
        }
        ArmorDesign design = new ArmorDesign(this.accentColor & COLOR_MASK, this.emblem);
        switch (this.action) {
            case CRAFT -> menu.craft(this.setIndex, this.mainColor & COLOR_MASK, design);
            case UPGRADE -> menu.upgrade();
            case CUSTOMIZE -> menu.customize(this.mainColor & COLOR_MASK, design);
        }
    }
}
