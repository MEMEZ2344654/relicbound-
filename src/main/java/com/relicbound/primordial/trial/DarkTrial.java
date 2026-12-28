package com.relicbound.primordial.trial;

import com.relicbound.entity.ModEntities;
import com.relicbound.entity.ShadowTwin;
import com.relicbound.primordial.PrimordialElement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

/** Something with the player's face steps out of the dark. It only stays while they are alone. */
final class DarkTrial extends Trial {
    static final double ALONE = 48.0;
    private static final int TIME_LIMIT = 7200;
    private static final int WARNING_TICKS = 80;

    private ShadowTwin twin;

    DarkTrial(ServerPlayer player, BlockPos center) {
        super(player, PrimordialElement.DARK, center);
        this.sound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.5F);
    }

    static boolean isAlone(ServerPlayer player) {
        return player.level().players().stream().noneMatch(other -> other != player && !other.isSpectator() && other.distanceToSqr(player) < ALONE * ALONE);
    }

    ShadowTwin twin() {
        return this.twin;
    }

    @Override
    Result run() {
        if (!isAlone(this.player) || this.time > TIME_LIMIT) {
            return Result.FAILED;
        }
        if (this.time < WARNING_TICKS) {
            this.show(this.step("warning"), (double) this.time / WARNING_TICKS);
            if (this.time % 20 == 0) {
                this.sound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.6F + this.time * 0.004F);
                this.motes(this.player.position().add(0.0, 0.2, 0.0), 30, 1.2);
            }
            return Result.RUNNING;
        }
        if (this.twin == null) {
            this.twin = ModEntities.SHADOW_TWIN.get().create(this.level, EntitySpawnReason.TRIGGERED);
            if (this.twin == null) {
                return Result.FAILED;
            }
            // Behind the player, where nobody looks.
            Vec3 behind = this.player.position().subtract(Vec3.directionFromRotation(0.0F, this.player.getYRot()).scale(3.0));
            this.twin.mirror(this.player, false);
            this.twin.addTag(MOB_TAG);
            this.twin.snapTo(this.level.noCollision(this.twin, this.twin.getDimensions(this.twin.getPose()).makeBoundingBox(behind)) ? behind : this.player.position());
            this.level.addFreshEntity(this.twin);
            this.mobs.add(this.twin);
            this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.5F, 0.6F);
        }
        if (this.twin.isDeadOrDying()) {
            return Result.WON;
        }
        if (this.twin.isRemoved() || this.twin.distanceTo(this.player) > ALONE) {
            return Result.FAILED;
        }
        this.show(this.step(this.twin.isFaded() ? "faded" : "fight"), this.twin.getHealth() / this.twin.getMaxHealth());
        return Result.RUNNING;
    }

    @Override
    void end() {
        super.end();
        if (this.twin != null) {
            this.twin.dismissImages();
        }
    }
}
