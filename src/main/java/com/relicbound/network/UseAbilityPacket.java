package com.relicbound.network;

import com.relicbound.ability.Ability;
import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.affix.AbilityAffix;
import com.relicbound.armor.WornArmor;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RolledGear;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Tells the server that the player pressed an ability key. The server works out which ability, if any, that means. */
public record UseAbilityPacket(Source source) {
    public enum Source {
        ARMOR,
        HELD_ITEM
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, UseAbilityPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> buffer.writeEnum(packet.source), buffer -> new UseAbilityPacket(buffer.readEnum(Source.class)));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (this.source == Source.ARMOR) {
            WornArmor worn = WornArmor.of(player);
            if (worn != null) {
                AbilityCooldowns.tryActivate(player, worn.set().ability(), worn.level());
            }
        } else {
            RolledGear gear = Gear.get(player.getMainHandItem());
            Ability ability = AbilityAffix.find(gear);
            if (ability != null) {
                AbilityCooldowns.tryActivate(player, ability, gear.rarity().abilityLevel());
            }
        }
    }
}
