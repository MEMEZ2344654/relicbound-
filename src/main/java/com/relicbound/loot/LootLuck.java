package com.relicbound.loot;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

/** Finds the player behind a loot roll: whoever opened the chest, or whoever killed the mob. */
final class LootLuck {
    private LootLuck() {
    }

    static float of(LootContext context) {
        return player(context) instanceof ServerPlayer player ? GearRoller.luck(player) : context.getLuck();
    }

    static @Nullable Player player(LootContext context) {
        Player killer = context.getOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER);
        return killer != null ? killer : context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof Player opener ? opener : null;
    }
}
