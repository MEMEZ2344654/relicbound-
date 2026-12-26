package com.relicbound.boss;

import com.relicbound.entity.ModEntities;
import com.relicbound.sound.ModSounds;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Boss of the crypt: a dead king with a greatsword who opens graves under his enemies and calls his guard. */
public final class Gravelord extends DungeonBoss {
    private static final double SWORD_RANGE = 3.8;
    private static final int MAX_GUARDS = 4;

    public Gravelord(EntityType<? extends Gravelord> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 220.0)
            .add(Attributes.ATTACK_DAMAGE, 9.0)
            .add(Attributes.MOVEMENT_SPEED, 0.27)
            .add(Attributes.ARMOR, 6.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0x63D6C2;
    }

    @Override
    protected void keepUp(LivingEntity target, double distance) {
        if (distance > 3.0) {
            this.getNavigation().moveTo(target, this.isEnraged() ? 1.25 : 1.0);
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    protected List<BossAttack> createAttacks() {
        return List.of(new Cleave(), new OpenGraves(), new CallGuards(), new SoulNova());
    }

    private final class Cleave extends BossAttack {
        private Cleave() {
            super(BossAnimation.CLEAVE, 32, 10, 6);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 5.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            if (tick < 10) {
                Gravelord.this.face(target.position());
            } else if (tick == 16) {
                Vec3 front = Gravelord.this.position().add(Vec3.directionFromRotation(0.0F, Gravelord.this.yBodyRot).scale(2.5));
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y + 1.2, front.z, 6, 1.2, 0.3, 1.2, 0.0);
                Gravelord.this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
                Gravelord.this.strikeCone(level, SWORD_RANGE, 0.2, 1.0F, player ->
                    player.knockback(1.0, Gravelord.this.getX() - player.getX(), Gravelord.this.getZ() - player.getZ()));
            }
        }
    }

    /** Rows of graves open, starting at the boss and running past the target. Enraged, there are three rows. */
    private final class OpenGraves extends BossAttack {
        private OpenGraves() {
            super(BossAnimation.SLAM, 40, 90, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            if (tick < 12) {
                Gravelord.this.face(target.position());
            } else if (tick == 14) {
                Vec3 start = Gravelord.this.floorBelow(Gravelord.this);
                Gravelord.this.playSound(SoundEvents.MACE_SMASH_GROUND, 1.5F, 0.6F);
                int rows = Gravelord.this.isEnraged() ? 1 : 0;
                for (int row = -rows; row <= rows; row++) {
                    Vec3 direction = Vec3.directionFromRotation(0.0F, Gravelord.this.yBodyRot + row * 32.0F);
                    for (int step = 1; step <= 8; step++) {
                        Gravelord.this.warn(start.add(direction.scale(step * 2.2)), 1.3, 12 + step * 3, ParticleTypes.SOUL, SoundEvents.EVOKER_FANGS_ATTACK, player -> {
                            if (Gravelord.this.strike(player, 0.8F)) {
                                player.push(0.0, 0.5, 0.0);
                                player.hurtMarked = true;
                            }
                        });
                    }
                }
            }
        }
    }

    private final class CallGuards extends BossAttack {
        private CallGuards() {
            super(BossAnimation.INVOKE, 45, 400, 5);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return Gravelord.this.level() instanceof ServerLevel level && Gravelord.this.livingHelpers(level) < MAX_GUARDS - 1;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            if (tick == 0) {
                Gravelord.this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.6F);
            } else if (tick == 30) {
                Gravelord.this.summon(level, ModEntities.CRYPTBOUND.get(), Gravelord.this.isEnraged() ? 3 : 2);
            }
        }
    }

    private final class SoulNova extends BossAttack {
        private SoulNova() {
            super(BossAnimation.SLAM, 40, 160, 4);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return Gravelord.this.isEnraged() && distance < 10.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            if (tick == 0) {
                Gravelord.this.playSound(SoundEvents.SOUL_ESCAPE.value(), 2.0F, 0.5F);
            } else if (tick == 14 || tick == 30) {
                Gravelord.this.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5F, 0.6F);
                Gravelord.this.sendWave(14.0, ParticleTypes.SOUL_FIRE_FLAME, player -> {
                    if (Gravelord.this.strike(player, 0.7F)) {
                        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), Gravelord.this);
                    }
                });
            }
        }
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.GRAVELORD_ROAR.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GRAVELORD_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }
}
