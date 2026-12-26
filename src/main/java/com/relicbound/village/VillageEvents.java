package com.relicbound.village;

import com.relicbound.dungeon.DungeonManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Connects villages with the game. */
public final class VillageEvents {
    private static final int VILLAGER_KILLED = -25;

    private VillageEvents() {
    }

    public static void register() {
        TickEvent.LevelTickEvent.Post.BUS.addListener(event -> {
            if (event.level() instanceof ServerLevel level) {
                SettlementManager.tick(level);
            }
        });
        EntityJoinLevelEvent.BUS.addListener(VillageEvents::onJoin);
        LivingDeathEvent.BUS.addListener(VillageEvents::onDeath);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            if (event.getEntity().level() instanceof ServerLevel level && !DungeonManager.isDungeon(level)) {
                SettlementManager.forget(event.getEntity().getUUID(), level);
            }
        });
    }

    /** Attacks start over after a restart, so what was left of them has to go. */
    private static boolean onJoin(EntityJoinLevelEvent event) {
        return event.loadedFromDisk() && !event.getLevel().isClientSide() && event.getEntity().getTags().contains(VillageEvent.RAIDER_TAG);
    }

    private static boolean onDeath(LivingDeathEvent event) {
        if (event.getEntity().level() instanceof ServerLevel level && event.getEntity() instanceof AbstractVillager
            && event.getSource().getEntity() instanceof ServerPlayer player && !player.isCreative()) {
            Settlement village = SettlementManager.at(level, event.getEntity().blockPosition());
            if (village != null) {
                village.addReputation(player, VILLAGER_KILLED);
            }
        }
        return false;
    }
}
