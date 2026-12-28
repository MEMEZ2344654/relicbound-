package com.relicbound.boss;

import com.relicbound.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Guards the artifacts of flesh and greed. Every wound it causes heals it, so keeping away from its claws wins the fight. */
public final class BloodthornTyrant extends CursedBoss {
    private static final float HEAL_PER_HIT = 0.015F;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(0xB01028, 1.6F);

    public BloodthornTyrant(EntityType<? extends BloodthornTyrant> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 260.0)
            .add(Attributes.ATTACK_DAMAGE, 9.0)
            .add(Attributes.MOVEMENT_SPEED, 0.29)
            .add(Attributes.ARMOR, 6.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0xE0405A;
    }

    @Override
    protected void keepUp(LivingEntity target, double distance) {
        if (distance > 2.8) {
            this.getNavigation().moveTo(target, this.isEnraged() ? 1.3 : 1.05);
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    protected List<BossAttack> createAttacks() {
        return List.of(new Claws(), new Leap(), new ThornRow(), new BloodRain());
    }

    /** Hurts a player and drinks from the wound. */
    private boolean feed(Player player, float factor) {
        if (!this.strike(player, factor)) {
            return false;
        }
        this.heal(this.getMaxHealth() * HEAL_PER_HIT);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(BLOOD, player.getX(), player.getY(0.6), player.getZ(), 14, 0.3, 0.4, 0.3, 0.0);
        }
        return true;
    }

    /** Three quick swings while walking forward. */
    private final class Claws extends BossAttack {
        private Claws() {
            super(BossAnimation.CLAWS, 48, 10, 6);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 5.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            BloodthornTyrant boss = BloodthornTyrant.this;
            if (tick % 12 < 7) {
                boss.face(target.position());
            }
            if (tick == 12 || tick == 24 || tick == 36) {
                Vec3 facing = Vec3.directionFromRotation(0.0F, boss.yBodyRot);
                boss.setDeltaMovement(facing.x * 0.55, boss.getDeltaMovement().y, facing.z * 0.55);
                Vec3 front = boss.position().add(facing.scale(2.2));
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y + 1.4, front.z, 4, 0.8, 0.3, 0.8, 0.0);
                boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                boss.strikeConeWith(level, 2.8, 0.3, player -> boss.feed(player, 0.7F));
            }
        }
    }

    /** Jumps at a marked spot and lands hard. */
    private final class Leap extends BossAttack {
        private static final int TAKE_OFF = 16;
        private static final int FLIGHT = 16;

        private Vec3 goal = Vec3.ZERO;

        private Leap() {
            super(BossAnimation.SLAM, 50, 110, 5);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance > 5.0 && distance < 18.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            BloodthornTyrant boss = BloodthornTyrant.this;
            if (tick == 0) {
                boss.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 0.7F);
            }
            if (tick < TAKE_OFF) {
                boss.face(target.position());
                this.goal = boss.floorBelow(target);
            } else if (tick == TAKE_OFF) {
                boss.warn(this.goal, 3.6, FLIGHT, BLOOD, SoundEvents.MACE_SMASH_GROUND_HEAVY, player -> {
                    if (boss.feed(player, 1.2F)) {
                        player.push(0.0, 0.5, 0.0);
                        player.hurtMarked = true;
                    }
                });
                Vec3 way = this.goal.subtract(boss.position());
                boss.setDeltaMovement(way.x / FLIGHT * 1.35, 0.72, way.z / FLIGHT * 1.35);
                boss.hurtMarked = true;
            } else if (tick == TAKE_OFF + FLIGHT) {
                boss.teleportTo(this.goal.x, Math.max(this.goal.y, boss.getY()), this.goal.z);
                boss.setDeltaMovement(0.0, -0.6, 0.0);
                if (boss.isEnraged()) {
                    boss.sendWave(11.0, ParticleTypes.CRIMSON_SPORE, player -> boss.feed(player, 0.5F));
                }
            }
        }
    }

    /** Thorns break out of the ground in a wide fan. */
    private final class ThornRow extends BossAttack {
        private ThornRow() {
            super(BossAnimation.SLAM, 40, 90, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            BloodthornTyrant boss = BloodthornTyrant.this;
            if (tick < 12) {
                boss.face(target.position());
            } else if (tick == 14) {
                boss.playSound(SoundEvents.MACE_SMASH_GROUND, 1.5F, 0.5F);
                int rows = boss.isEnraged() ? 2 : 1;
                for (int row = -rows; row <= rows; row++) {
                    Vec3 direction = Vec3.directionFromRotation(0.0F, boss.yBodyRot + row * 26.0F);
                    for (int step = 1; step <= 6; step++) {
                        boss.warn(boss.position().add(direction.scale(step * 2.3)), 1.2, 14 + step * 3, ParticleTypes.CRIT, SoundEvents.EVOKER_FANGS_ATTACK, player -> {
                            if (boss.feed(player, 0.6F)) {
                                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), boss);
                            }
                        });
                    }
                }
            }
        }
    }

    /** Enraged: blood boils up under every player, again and again. */
    private final class BloodRain extends BossAttack {
        private BloodRain() {
            super(BossAnimation.INVOKE, 64, 160, 5);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return BloodthornTyrant.this.isEnraged();
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            BloodthornTyrant boss = BloodthornTyrant.this;
            if (tick == 0) {
                boss.playSound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.6F);
            }
            if (tick >= 10 && tick % 9 == 0) {
                for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(24.0), DangerZone::isVictim)) {
                    boss.warn(boss.floorBelow(player), 2.0, 20, BLOOD, SoundEvents.HONEY_BLOCK_BREAK, hit -> boss.feed(hit, 0.6F));
                }
                boss.warn(boss.randomSpot(), 2.0, 20, BLOOD, SoundEvents.HONEY_BLOCK_BREAK, hit -> boss.feed(hit, 0.6F));
            }
        }
    }

    @Override
    protected void checkFallDamage(double fallen, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.TYRANT_ROAR.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TYRANT_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.7F;
    }
}
