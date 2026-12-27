package com.relicbound.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Glides between the islands of Skyreach in wide circles, and dives away when it is hurt. */
public final class Skyray extends PathfinderMob {
    private Vec3 course = Vec3.ZERO;
    private int courseTicks;
    private int fleeTicks;

    public Skyray(EntityType<? extends Skyray> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    public static boolean canSpawn(EntityType<Skyray> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return Mosshorn.isRealmGround(level.getBlockState(pos.below())) || level.isEmptyBlock(pos) && level.canSeeSky(pos);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || !this.isAlive() || this.isNoAi()) {
            return;
        }
        this.fleeTicks = Math.max(0, this.fleeTicks - 1);
        if (--this.courseTicks <= 0 || this.horizontalCollision) {
            this.chooseCourse();
        }
        double speed = this.fleeTicks > 0 ? 0.42 : 0.2;
        this.setDeltaMovement(this.getDeltaMovement().lerp(this.course.scale(speed), 0.06));
        Vec3 motion = this.getDeltaMovement();
        if (motion.horizontalDistanceSqr() > 1.0E-4) {
            float yaw = (float) Math.toDegrees(Math.atan2(-motion.x, motion.z));
            this.setYRot(yaw);
            this.setYBodyRot(yaw);
            this.setYHeadRot(yaw);
            this.setXRot((float) Math.toDegrees(-Math.atan2(motion.y, motion.horizontalDistance())));
        }
    }

    /** Turns a little, and stays between 6 and 20 blocks above the ground. Over the void, it keeps its height. */
    private void chooseCourse() {
        float turn = this.horizontalCollision ? 130.0F + this.random.nextFloat() * 100.0F : (this.random.nextFloat() - 0.4F) * 70.0F;
        Vec3 ahead = Vec3.directionFromRotation(0.0F, this.getYRot() + turn);
        int ground = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, this.getBlockX(), this.getBlockZ());
        double height = ground > this.level().getMinY() ? this.getY() - ground : 12.0;
        double climb = height < 6.0 ? 0.5 : height > 20.0 ? -0.35 : (this.random.nextDouble() - 0.5) * 0.3;
        if (this.getY() > this.level().getMaxY() - 10) {
            climb = -0.4;
        }
        this.course = ahead.add(0.0, climb, 0.0).normalize();
        this.courseTicks = 30 + this.random.nextInt(50);
    }

    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float amount) {
        super.actuallyHurt(level, source, amount);
        this.fleeTicks = 100;
        this.courseTicks = 0;
    }

    @Override
    public void travel(Vec3 input) {
        this.travelFlying(Vec3.ZERO, 0.0F);
    }

    @Override
    protected void checkFallDamage(double fallen, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_FLAP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }
}
