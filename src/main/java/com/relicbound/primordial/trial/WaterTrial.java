package com.relicbound.primordial.trial;

import com.relicbound.primordial.PrimordialElement;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Five tides rise against whoever wakes the drowned altar. Leaving the water means giving up. */
final class WaterTrial extends Trial {
    private static final int WAVES = 5;
    private static final int TICKS_PER_WAVE = 1500;
    private static final int PAUSE_TICKS = 80;
    private static final int DRY_TICKS = 100;
    private static final double REACH = 28.0;

    private int wave;
    private int clock;
    private int dry;
    private int waveSize = 1;
    private boolean fighting;

    WaterTrial(ServerPlayer player, BlockPos center) {
        super(player, PrimordialElement.WATER, center);
    }

    @Override
    Result run() {
        this.dry = this.player.isInWater() ? 0 : this.dry + 1;
        if (this.dry > DRY_TICKS || !this.player.blockPosition().closerThan(this.center, REACH)) {
            return Result.FAILED;
        }
        this.clock++;
        if (this.time % 10 == 0) {
            this.circle(Vec3.atCenterOf(this.center).add(0.0, 0.5, 0.0), 2.0 + this.time % 60 / 10.0, 24);
        }
        if (this.mobs.isEmpty()) {
            if (this.fighting) {
                this.fighting = false;
                this.clock = 0;
            }
            if (this.wave == WAVES) {
                return Result.WON;
            }
            this.show(this.step("rising", this.wave + 1, WAVES), (double) this.clock / PAUSE_TICKS);
            if (this.clock >= PAUSE_TICKS) {
                this.rise();
            }
            return Result.RUNNING;
        }
        if (this.dry > 0) {
            this.show(this.step("dry"), 1.0 - (double) this.dry / DRY_TICKS);
        } else {
            this.show(this.step("fight", this.wave, WAVES), (double) this.mobs.size() / this.waveSize);
        }
        if (this.clock > TICKS_PER_WAVE) {
            return Result.FAILED;
        }
        this.hunt();
        for (Mob mob : this.mobs) {
            // Nobody hides from a tide.
            if (this.time % 100 == 0 && !mob.blockPosition().closerThan(this.player.blockPosition(), REACH)) {
                BlockPos spot = this.spot();
                mob.teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
            }
        }
        return Result.RUNNING;
    }

    private void rise() {
        this.wave++;
        this.clock = 0;
        this.fighting = true;
        List<EntityType<? extends Mob>> kinds = this.wave == WAVES ? List.of(EntityType.ELDER_GUARDIAN, EntityType.DROWNED, EntityType.DROWNED, EntityType.DROWNED)
            : this.wave % 2 == 0 ? List.of(EntityType.GUARDIAN, EntityType.GUARDIAN, EntityType.DROWNED) : List.of(EntityType.DROWNED, EntityType.DROWNED, EntityType.DROWNED);
        kinds.forEach(kind -> this.summon(kind, this.spot(), 1.0F));
        for (int extra = 1; extra < this.wave; extra++) {
            this.summon(extra % 2 == 0 ? EntityType.GUARDIAN : EntityType.DROWNED, this.spot(), 1.0F);
        }
        this.waveSize = Math.max(1, this.mobs.size());
        this.sound(SoundEvents.ELDER_GUARDIAN_CURSE, 0.8F, 1.0F + 0.1F * this.wave);
    }

    /** Somewhere in the water around the player. */
    private BlockPos spot() {
        for (int attempt = 0; attempt < 40; attempt++) {
            BlockPos pos = this.player.blockPosition().offset(this.level.getRandom().nextInt(21) - 10, this.level.getRandom().nextInt(9) - 3, this.level.getRandom().nextInt(21) - 10);
            if (this.level.getFluidState(pos).is(FluidTags.WATER) && this.level.getFluidState(pos.above()).is(FluidTags.WATER) && !pos.closerThan(this.player.blockPosition(), 5.0)) {
                return pos;
            }
        }
        return this.center.above(2);
    }
}
