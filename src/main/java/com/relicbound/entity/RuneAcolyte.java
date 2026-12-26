package com.relicbound.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;

/** Sanctum: throws volleys of bolts and blinks away when someone gets close. */
public final class RuneAcolyte extends Monster {
    private static final int BLINK_COOLDOWN = 80;
    private static final int BLINK_RANGE = 7;

    private int nextBlink;

    public RuneAcolyte(EntityType<? extends RuneAcolyte> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new BoltAttackGoal(this, MagicBolt.Kind.ARCANE, 3, 50));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 26.0)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && source.getDirectEntity() instanceof Player && this.tickCount >= this.nextBlink) {
            this.nextBlink = this.tickCount + BLINK_COOLDOWN;
            this.blink(level);
        }
        return hurt;
    }

    private void blink(ServerLevel level) {
        for (int tries = 0; tries < 16; tries++) {
            double x = this.getX() + this.random.nextInt(BLINK_RANGE * 2 + 1) - BLINK_RANGE;
            double z = this.getZ() + this.random.nextInt(BLINK_RANGE * 2 + 1) - BLINK_RANGE;
            // Only to places it can see, so it never ends up in the next room.
            if (level.clip(new ClipContext(this.getEyePosition(), new Vec3(x, this.getEyeY(), z),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS
                && this.randomTeleport(x, this.getY() + 1.0, z, false)) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.xo, this.yo + 1.0, this.zo, 25, 0.3, 0.6, 0.3, 0.05);
                this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.0F, 1.0F);
                return;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ILLUSIONER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ILLUSIONER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ILLUSIONER_DEATH;
    }
}
