package com.relicbound.quest;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Connects quests with the game. */
public final class QuestEvents {
    private QuestEvents() {
    }

    public static void register() {
        AddReloadListenerEvent.BUS.addListener(event -> event.addListener(new QuestTemplates()));
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> sync(event.getEntity()));
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(event -> sync(event.getEntity()));
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Quests.unload(player);
            }
        });
        LivingDeathEvent.BUS.addListener(event -> {
            if (event.getSource().getEntity() instanceof ServerPlayer player && event.getEntity() != player) {
                Quests.onSlain(player, event.getEntity().getType());
            }
            return false;
        });
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Quests.sync(serverPlayer);
        }
    }
}
