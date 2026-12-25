package com.relicbound.network;

import com.relicbound.armor.WornArmor;
import com.relicbound.config.ServerConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Tells the server that the player pressed the ability key. The server works out which ability, if any, that means. */
public record UseArmorAbilityPacket() {
    public static final StreamCodec<RegistryFriendlyByteBuf, UseArmorAbilityPacket> STREAM_CODEC = StreamCodec.unit(new UseArmorAbilityPacket());

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        WornArmor worn = WornArmor.of(player);
        ItemStack cooldownItem = WornArmor.cooldownItem(player);
        if (worn != null && !player.getCooldowns().isOnCooldown(cooldownItem) && worn.set().ability().activate(player, worn.level())) {
            int cooldown = (int) Math.round(worn.set().ability().cooldownTicks() * ServerConfig.ABILITY_COOLDOWN.get());
            if (cooldown > 0) {
                player.getCooldowns().addCooldown(cooldownItem, cooldown);
            }
        }
    }
}
