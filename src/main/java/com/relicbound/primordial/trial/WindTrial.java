package com.relicbound.primordial.trial;

import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The wind carries the player wherever they look. They have to catch twenty gusts, each faster than the one before, and never touch anything. */
final class WindTrial extends Trial {
    private static final int GUSTS = 20;
    private static final int START_TICKS = 50;
    private static final double MIN_SPEED = 0.55;
    private static final double MAX_SPEED = 1.05;
    private static final double MAX_DISTANCE = 70.0;
    /** Darker than the element itself, to stand out against the sky. */
    private static final DustParticleOptions GUST_COLOR = new DustParticleOptions(0x1490A8, 2.2F);
    /** The next gust is never straight behind the player. The first one is right in front. */
    private static final double MAX_TURN = Math.toRadians(115.0);
    private static final double FIRST_TURN = Math.toRadians(25.0);

    private int caught;
    private int clock;
    private int limit = 200;
    private Vec3 motion = new Vec3(0.0, 0.58, 0.0);
    private Vec3 gust;
    private Vec3 last;

    WindTrial(ServerPlayer player, BlockPos center) {
        super(player, PrimordialElement.WIND, center);
        this.last = player.position().add(0.0, 14.0, 0.0);
        this.gust = this.nextGust();
        player.stopRiding();
        this.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.5F, 0.7F);
    }

    private double speed() {
        return MIN_SPEED + (MAX_SPEED - MIN_SPEED) * this.caught / GUSTS;
    }

    private double radius() {
        return 3.2 - 1.4 * this.caught / GUSTS;
    }

    Vec3 gust() {
        return this.gust;
    }

    private Vec3 nextGust() {
        for (int attempt = 0; attempt < 60; attempt++) {
            // After many tries in vain any direction is fine.
            double turn = attempt > 40 ? Math.PI : this.caught == 0 ? FIRST_TURN : MAX_TURN;
            double angle = Math.toRadians(this.player.getYRot() + 90.0F) + (this.level.getRandom().nextDouble() * 2.0 - 1.0) * turn;
            double distance = 13.0 + this.level.getRandom().nextDouble() * 10.0;
            Vec3 spot = this.last.add(Math.cos(angle) * distance, (this.level.getRandom().nextDouble() - 0.5) * (this.caught == 0 ? 3.0 : 14.0), Math.sin(angle) * distance);
            double up = spot.y - this.center.getY();
            if (up > 9.0 && up < 45.0 && spot.subtract(Vec3.atCenterOf(this.center)).horizontalDistance() < MAX_DISTANCE - 15.0
                && spot.y < this.level.getMaxY() - 6 && this.level.noCollision(AABB.ofSize(spot, 7.0, 7.0, 7.0))) {
                return spot;
            }
        }
        return Vec3.atCenterOf(this.center).add(0.0, 16.0, 0.0);
    }

    @Override
    Result run() {
        this.clock++;
        if (this.time > START_TICKS && (this.player.onGround() || this.player.horizontalCollision) || this.player.isInWater() || this.player.isPassenger()
            || this.player.position().distanceTo(Vec3.atCenterOf(this.center)) > MAX_DISTANCE + 30.0 || this.clock > this.limit) {
            return Result.FAILED;
        }
        // Wings are no help here. The wind does not share.
        if (this.player.getAbilities().flying) {
            this.player.getAbilities().flying = false;
            this.player.onUpdateAbilities();
        }
        if (this.player.isFallFlying()) {
            this.player.stopFallFlying();
        }
        if (this.time > START_TICKS / 2) {
            this.motion = this.motion.lerp(this.player.getLookAngle().scale(this.speed()), 0.16);
        }
        // Servers throw out players who float for no reason they know.
        this.player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10, 0, true, false, false));
        this.player.setDeltaMovement(this.motion);
        this.player.hurtMarked = true;
        this.player.resetFallDistance();

        this.show(this.step("chase", this.caught, GUSTS), 1.0 - (double) this.clock / this.limit);
        if (this.time % 2 == 0) {
            this.drawGust();
            this.level.sendParticles(ParticleTypes.CLOUD, this.player.getX(), this.player.getY(), this.player.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
        }
        if (this.player.getBoundingBox().getCenter().distanceTo(this.gust) < this.radius()) {
            this.caught++;
            this.motes(this.gust, 40, 0.8);
            this.sound(SoundEvents.BREEZE_JUMP, 1.2F, 0.8F + 0.04F * this.caught);
            if (this.caught == GUSTS) {
                return Result.WON;
            }
            this.last = this.gust;
            this.gust = this.nextGust();
            this.clock = 0;
            this.limit = (int) (this.last.distanceTo(this.gust) / this.speed() * 2.0) + 35;
        }
        return Result.RUNNING;
    }

    /** A ring that faces the player, and a trail toward it. */
    private void drawGust() {
        Vec3 eye = this.player.getEyePosition();
        Vec3 way = this.gust.subtract(eye);
        Vec3 look = way.normalize();
        Vec3 side = look.cross(new Vec3(0.0, 1.0, 0.0));
        side = side.lengthSqr() < 1.0E-3 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
        Vec3 up = side.cross(look);
        double radius = this.radius();
        for (int point = 0; point < 22; point++) {
            double angle = Math.PI * 2.0 * point / 22.0 + this.time * 0.1;
            Vec3 spot = this.gust.add(side.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius));
            this.level.sendParticles(GUST_COLOR, true, true, spot.x, spot.y, spot.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        this.level.sendParticles(ParticleTypes.END_ROD, true, true, this.gust.x, this.gust.y, this.gust.z, 1, 0.1, 0.1, 0.1, 0.0);
        for (double along = 2.0; along < Math.min(8.0, way.length()); along += 0.75) {
            Vec3 spot = eye.add(look.scale(along));
            this.level.sendParticles(GUST_COLOR, true, true, spot.x, spot.y - 0.4, spot.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /** Nobody falls to their death for losing, or for winning. */
    @Override
    void end() {
        super.end();
        if (this.player.isAlive() && !this.player.isRemoved()) {
            this.player.resetFallDistance();
            this.player.removeEffect(MobEffects.LEVITATION);
            this.player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0));
        }
    }
}
