package com.relicbound.dungeon;

import com.relicbound.block.CrumblingWallBlock;
import com.relicbound.entity.DungeonMobs;
import com.relicbound.item.ModItems;
import com.relicbound.network.DungeonStatusPacket;
import com.relicbound.network.ModNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.eventbus.api.listener.Priority;

import java.util.List;

/** The rules that hold inside dungeons: nobody digs through walls, and falling is not the end. */
public final class DungeonEvents {
    private DungeonEvents() {
    }

    public static void register() {
        TickEvent.LevelTickEvent.Post.BUS.addListener(DungeonEvents::onLevelTick);
        LivingDeathEvent.BUS.addListener(Priority.HIGH, DungeonEvents::onDeath);
        EntityJoinLevelEvent.BUS.addListener(DungeonEvents::onEntityJoin);
        PlayerEvent.BreakSpeed.BUS.addListener(Priority.HIGH, DungeonEvents::onBreakSpeed);
        BlockEvent.BreakEvent.BUS.addListener(Priority.HIGH, DungeonEvents::onBreak);
        BlockEvent.EntityPlaceEvent.BUS.addListener(Priority.HIGH, DungeonEvents::onPlace);
        BlockEvent.EntityMultiPlaceEvent.BUS.addListener(Priority.HIGH, DungeonEvents::onPlace);
        FillBucketEvent.BUS.addListener(Priority.HIGH, DungeonEvents::onBucket);
        ExplosionEvent.Detonate.BUS.addListener(DungeonEvents::onExplosion);
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(DungeonEvents::onChangedDimension);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> checkPlace(event.getEntity()));
    }

    private static void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (event.level() instanceof ServerLevel level && DungeonManager.isDungeon(level)) {
            DungeonManager.get(level).tick(level);
            if (level.getGameTime() % 20 == 0) {
                List.copyOf(level.players()).forEach(DungeonEvents::checkPlace);
            }
        }
    }

    /** Sends players home whose dungeon is gone, for example because it was closed while they were offline. */
    private static void checkPlace(Player player) {
        if (player instanceof ServerPlayer serverPlayer && DungeonManager.isDungeon(player.level()) && !player.isCreative() && !player.isSpectator()
            && player.isAlive() && DungeonManager.at(player.level(), player.blockPosition()) == null) {
            DungeonManager.leave(serverPlayer);
        }
    }

    private static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        DungeonRun run = DungeonManager.at(player.level(), player.blockPosition());
        if (run != null) {
            run.forget(player);
        } else if (event.getFrom() == DungeonManager.DIMENSION) {
            ModNetwork.sendToPlayer(player, new DungeonStatusPacket(null));
        }
    }

    private static boolean onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || !DungeonManager.isDungeon(level)) {
            return false;
        }
        DungeonRun run = DungeonManager.at(level, event.getEntity().blockPosition());
        if (run == null) {
            return false;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            // The kill command and the void still work as always.
            if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return false;
            }
            run.onPlayerFell(level, player);
            return true;
        }
        if (DungeonMobs.isElite(event.getEntity())) {
            ItemEntity key = new ItemEntity(level, event.getEntity().getX(), event.getEntity().getY(0.5), event.getEntity().getZ(), new ItemStack(ModItems.VAULT_KEY.get()));
            key.setGlowingTag(true);
            key.setUnlimitedLifetime();
            key.setInvulnerable(true);
            level.addFreshEntity(key);
        }
        return false;
    }

    /** Fights start over after a restart, so what was left of them has to go. */
    private static boolean onEntityJoin(EntityJoinLevelEvent event) {
        return event.loadedFromDisk() && DungeonManager.isDungeon(event.getLevel()) && !event.getLevel().isClientSide()
            && DungeonMobs.belongsToDungeon(event.getEntity());
    }

    private static boolean isProtected(Player player, BlockState state) {
        return DungeonManager.isDungeon(player.level()) && !player.isCreative() && !(state.getBlock() instanceof CrumblingWallBlock);
    }

    private static boolean onBreakSpeed(PlayerEvent.BreakSpeed event) {
        return isProtected(event.getEntity(), event.getState());
    }

    private static boolean onBreak(BlockEvent.BreakEvent event) {
        if (!isProtected(event.getPlayer(), event.getState())) {
            return false;
        }
        // Canceling only keeps other listeners from reacting. The result is what protects the block.
        event.setResult(Result.DENY);
        return true;
    }

    private static boolean onPlace(BlockEvent.EntityPlaceEvent event) {
        LevelAccessor level = event.getLevel();
        return level instanceof Level real && DungeonManager.isDungeon(real) && !(event.getEntity() instanceof Player player && player.isCreative());
    }

    private static boolean onBucket(FillBucketEvent event) {
        return DungeonManager.isDungeon(event.getEntity().level()) && !event.getEntity().isCreative();
    }

    private static void onExplosion(ExplosionEvent.Detonate event) {
        if (DungeonManager.isDungeon(event.getLevel())) {
            event.getAffectedBlocks().clear();
        }
    }
}
