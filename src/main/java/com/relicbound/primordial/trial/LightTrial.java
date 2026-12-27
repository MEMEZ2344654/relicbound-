package com.relicbound.primordial.trial;

import com.relicbound.entity.ModEntities;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.Primordials;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import com.relicbound.progression.ProgressionEvents;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** A vigil from midnight to dawn at a beacon close to the sky, while everything that hates the light comes to put it out. */
final class LightTrial extends Trial {
    static final int MIN_HEIGHT = 180;
    static final int EARLIEST = 17000;
    static final int LATEST = 18600;
    private static final int VIGIL_TICKS = 5400;
    private static final int TICKS_PER_WAVE = 500;
    private static final int MAX_MOBS = 16;
    private static final double REACH = 24.0;

    private int wave;

    LightTrial(ServerPlayer player, BlockPos center) {
        super(player, PrimordialElement.LIGHT, center);
        this.sound(SoundEvents.BEACON_ACTIVATE, 3.0F, 0.7F);
    }

    /** Bosses the player has not beaten yet. The light only comes to those who fought all of them. */
    static List<EntityType<?>> missingBosses(ServerPlayer player) {
        PlayerProgress progress = Progression.get(player);
        return BuiltInRegistries.ENTITY_TYPE.get(ProgressionEvents.BOSSES).stream().flatMap(bosses -> bosses.stream()).<EntityType<?>>map(holder -> holder.value())
            .filter(type -> progress.bossKills(EntityType.getKey(type).toString()) == 0).toList();
    }

    static boolean isMidnight(Level level) {
        long time = level.getDayTime() % Primordials.DAY_TICKS;
        return time >= EARLIEST && time <= LATEST;
    }

    @Override
    Result run() {
        if (!this.level.getBlockState(this.center).is(Blocks.BEACON) || !this.player.blockPosition().closerThan(this.center, REACH)) {
            return Result.FAILED;
        }
        if (this.time >= VIGIL_TICKS) {
            return Result.WON;
        }
        this.show(this.step("vigil"), (double) this.time / VIGIL_TICKS);
        if (this.time % 10 == 0) {
            this.circle(Vec3.atCenterOf(this.center).add(0.0, 0.6, 0.0), 1.5, 14);
            this.level.sendParticles(ParticleTypes.END_ROD, this.center.getX() + 0.5, this.center.getY() + 3.0, this.center.getZ() + 0.5, 4, 0.1, 1.5, 0.1, 0.01);
        }
        this.hunt();
        if (this.time % TICKS_PER_WAVE == 60) {
            this.wave++;
            List<EntityType<? extends Mob>> kinds = List.of(ModEntities.UMBRAL_HUSK.get(), EntityType.WITHER_SKELETON, ModEntities.WAILING_SHADE.get(), ModEntities.CRYPTBOUND.get());
            for (int count = 0; count < 2 + this.wave / 2 && this.mobs.size() < MAX_MOBS; count++) {
                this.summon(kinds.get(this.level.getRandom().nextInt(kinds.size())), this.spot(), 0.8F + 0.05F * this.wave);
            }
            this.sound(SoundEvents.WITHER_AMBIENT, 1.5F, 0.6F);
        }
        return Result.RUNNING;
    }

    private BlockPos spot() {
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = this.level.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = 5.0 + this.level.getRandom().nextDouble() * 9.0;
            BlockPos ground = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                this.center.offset((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance)));
            if (Math.abs(ground.getY() - this.center.getY()) < 6) {
                return ground;
            }
        }
        // On a lonely pillar they come from the beacon itself.
        return this.center.above();
    }
}
