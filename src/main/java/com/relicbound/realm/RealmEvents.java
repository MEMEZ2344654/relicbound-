package com.relicbound.realm;

import com.relicbound.config.ServerConfig;
import com.relicbound.entity.ModEntities;
import com.relicbound.entity.Mosshorn;
import com.relicbound.entity.Skyray;
import com.relicbound.progression.Progression;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;

import java.util.Set;

/** Rules that only the realms have: what may appear where, and what happens to those who fall off an island. */
public final class RealmEvents {
    /** Monsters keep away from light that players put up. */
    private static final int MAX_BLOCK_LIGHT = 7;
    private static final int FALL_DEPTH = 24;
    private static final int GLIDE_TICKS = 1200;

    private RealmEvents() {
    }

    public static void register() {
        SpawnPlacementRegisterEvent.BUS.addListener(RealmEvents::onSpawnPlacements);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(RealmEvents::onPlayerTick);
    }

    private static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        SpawnPlacementRegisterEvent.Operation replace = SpawnPlacementRegisterEvent.Operation.REPLACE;
        Heightmap.Types ground = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        event.register(ModEntities.MOSSHORN.get(), SpawnPlacementTypes.ON_GROUND, ground, Mosshorn::canSpawn, replace);
        event.register(ModEntities.SKYRAY.get(), SpawnPlacementTypes.NO_RESTRICTIONS, ground, Skyray::canSpawn, replace);
        event.register(ModEntities.GLOAMSTALKER.get(), SpawnPlacementTypes.ON_GROUND, ground, RealmEvents::canMonsterSpawn, replace);
        event.register(ModEntities.SPORELING.get(), SpawnPlacementTypes.ON_GROUND, ground, RealmEvents::canMonsterSpawn, replace);
        event.register(ModEntities.STORMGUARD.get(), SpawnPlacementTypes.ON_GROUND, ground, RealmEvents::canMonsterSpawn, replace);
        event.register(ModEntities.GALE_SPRITE.get(), SpawnPlacementTypes.ON_GROUND, ground, RealmEvents::canMonsterSpawn, replace);
        event.register(ModEntities.UMBRAL_HUSK.get(), SpawnPlacementTypes.ON_GROUND, ground, RealmEvents::canMonsterSpawn, replace);
        event.register(ModEntities.VOID_MAW.get(), SpawnPlacementTypes.ON_GROUND, ground, RealmEvents::canMonsterSpawn, replace);
        event.register(ModEntities.RIFTWALKER.get(), SpawnPlacementTypes.ON_GROUND, ground, RealmEvents::canMonsterSpawn, replace);
    }

    /** The realms have no real night, so only light from blocks counts. */
    private static boolean canMonsterSpawn(EntityType<? extends Mob> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        return EntitySpawnReason.isSpawner(reason)
            || level.getBrightness(LightLayer.BLOCK, pos) <= MAX_BLOCK_LIGHT && random.nextDouble() < ServerConfig.REALM_CREATURES.get()
            && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    /** Who falls off an island of Skyreach falls out of the sky of the Overworld. */
    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()
            || player.getY() > player.level().getMinY() - FALL_DEPTH || Realm.of(player.level()) != Realm.SKYREACH) {
            return;
        }
        ServerLevel overworld = player.level().getServer().getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return;
        }
        BlockPos below = overworld.getWorldBorder().clampToBounds(player.position());
        player.stopRiding();
        player.teleport(new TeleportTransition(overworld, new Vec3(below.getX() + 0.5, overworld.getMaxY(), below.getZ() + 0.5), new Vec3(0.0, -0.5, 0.0),
            player.getYRot(), player.getXRot(), Set.<Relative>of(), TeleportTransition.DO_NOTHING));
        player.resetFallDistance();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, GLIDE_TICKS, 0));
        player.displayClientMessage(Component.translatable("gui.relicbound.realm.fell").withColor(Realm.SKYREACH.color()), true);
        Progression.award(player, "progression/fell_from_skyreach");
    }
}
