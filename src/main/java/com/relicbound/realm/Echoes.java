package com.relicbound.realm;

import com.relicbound.boss.CursedBossKind;
import com.relicbound.entity.ModEntities;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * What is left to do after the last boss: the rulers of the realms can be woken again as echoes, each a little stronger
 * than the one before. Every player works through the ten tiers of each ruler on their own.
 */
public final class Echoes {
    public static final int MAX_TIER = 10;

    private static final float HEALTH_PER_TIER = 0.25F;
    private static final float DAMAGE_PER_TIER = 0.12F;

    private Echoes() {
    }

    /** The echo a player wakes next, or -1 if they have not beaten the last boss yet. */
    public static int next(ServerPlayer player, CursedBossKind kind) {
        PlayerProgress progress = Progression.get(player);
        if (!player.hasInfiniteMaterials() && progress.bossKills(EntityType.getKey(ModEntities.THE_UNMADE.get()).toString()) == 0) {
            return -1;
        }
        return Math.min(MAX_TIER, progress.echo(EntityType.getKey(kind.type()).getPath()) + 1);
    }

    public static float health(int tier) {
        return 1.0F + HEALTH_PER_TIER * tier;
    }

    public static float damage(int tier) {
        return 1.0F + DAMAGE_PER_TIER * tier;
    }

    public static void record(ServerPlayer player, String boss, int tier) {
        boolean higher = tier > Progression.get(player).echo(boss);
        Progression.addEcho(player, boss, tier);
        Progression.award(player, "progression/first_echo");
        if (tier >= MAX_TIER) {
            Progression.award(player, "progression/last_echo");
        }
        if (higher) {
            player.sendSystemMessage(Component.translatable("gui.relicbound.echo.beaten", Component.translatable("enchantment.level." + tier)).withColor(0xFFD83D));
        }
    }
}
