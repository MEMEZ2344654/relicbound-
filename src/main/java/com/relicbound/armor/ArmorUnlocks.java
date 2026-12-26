package com.relicbound.armor;

import com.relicbound.config.ServerConfig;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/**
 * Which sets a player may craft. An unlock is an advancement, so Minecraft saves it with the player and data packs can
 * change how it is earned.
 */
public final class ArmorUnlocks {
    private ArmorUnlocks() {
    }

    public static boolean isUnlocked(ServerPlayer player, ArmorSet set) {
        if (set.unlockedBy() == null || player.hasInfiniteMaterials() || !ServerConfig.REQUIRE_UNLOCKS.get()) {
            return true;
        }
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(set.unlockedBy());
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    /** One bit per set, in the order of {@link ArmorSets#ALL}. */
    public static int unlockedMask(ServerPlayer player) {
        int mask = 0;
        for (int index = 0; index < ArmorSets.ALL.size(); index++) {
            if (isUnlocked(player, ArmorSets.ALL.get(index))) {
                mask |= 1 << index;
            }
        }
        return mask;
    }
}
