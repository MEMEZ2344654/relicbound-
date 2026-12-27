package com.relicbound.boss;

import com.relicbound.entity.ModEntities;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Ruler of the Gloamwild. The oldest tree of the forest is slow, but its roots are not, and they are everywhere. */
public final class Rootfather extends CursedBoss {
    private static final DustParticleOptions SPORES = new DustParticleOptions(0x5FE0C0, 1.5F);
    private static final BlockParticleOption SPLINTERS = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState());

    public Rootfather(EntityType<? extends Rootfather> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 320.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.ARMOR, 8.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.STEP_HEIGHT, 1.5)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0x5FE0C0;
    }

    @Override
    protected void keepUp(LivingEntity target, double distance) {
        if (distance > 3.8) {
            this.getNavigation().moveTo(target, this.isEnraged() ? 1.25 : 1.0);
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    protected List<BossAttack> createAttacks() {
        return List.of(new Sweep(), new Roots(), new SporeRain(), new Stomp(), new Grove());
    }

    @Override
    protected void onEnraged(ServerLevel level) {
        this.summon(level, ModEntities.SPORELING.get(), 4);
    }

    /** A wide swing with one of its branches. */
    private final class Sweep extends BossAttack {
        private Sweep() {
            super(BossAnimation.CLEAVE, 34, 10, 6);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 7.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            Rootfather boss = Rootfather.this;
            if (tick < 10) {
                boss.face(target.position());
            } else if (tick == 15) {
                Vec3 front = boss.position().add(Vec3.directionFromRotation(0.0F, boss.yBodyRot).scale(3.4));
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y + 1.5, front.z, 9, 1.7, 0.4, 1.7, 0.0);
                level.sendParticles(SPLINTERS, front.x, front.y + 0.5, front.z, 40, 1.6, 0.3, 1.6, 0.1);
                boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
                boss.strikeCone(level, 4.6, 0.1, 1.1F, player -> {
                    Vec3 away = player.position().subtract(boss.position()).multiply(1.0, 0.0, 1.0).normalize();
                    player.push(away.x * 1.1, 0.45, away.z * 1.1);
                    player.hurtMarked = true;
                });
            }
        }
    }

    /** Roots break out of the ground in straight lines and hold on to whoever they catch. */
    private final class Roots extends BossAttack {
        private static final int LENGTH = 10;

        private Roots() {
            super(BossAnimation.SLAM, 62, 70, 5);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            Rootfather boss = Rootfather.this;
            if (tick < 12) {
                boss.face(target.position());
            } else if (tick == 14) {
                boss.playSound(SoundEvents.ROOTED_DIRT_BREAK, 2.0F, 0.5F);
                Vec3 toward = target.position().subtract(boss.position()).multiply(1.0, 0.0, 1.0).normalize();
                int arms = boss.isEnraged() ? 6 : 3;
                for (int arm = 0; arm < arms; arm++) {
                    Vec3 direction = toward.yRot(boss.isEnraged() ? (float) (Math.PI * 2.0 * arm / arms) : (arm - 1) * 0.5F);
                    for (int step = 1; step <= LENGTH; step++) {
                        Vec3 spot = boss.position().add(direction.scale(1.0 + step * 1.9));
                        boss.warn(spot, 1.4, 12 + step * 3, SPLINTERS, SoundEvents.WOOD_BREAK, player -> boss.snare(player, 0.8F));
                    }
                }
            }
        }
    }

    private void snare(Player player, float factor) {
        if (this.strike(player, factor)) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 35, 4), this);
        }
    }

    /** Glowing spores drift down on everyone and poison the ground for a moment. */
    private final class SporeRain extends BossAttack {
        private SporeRain() {
            super(BossAnimation.INVOKE, 70, 120, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            Rootfather boss = Rootfather.this;
            if (tick == 0) {
                boss.playSound(SoundEvents.SNIFFER_SCENTING, 2.0F, 0.5F);
            }
            if (tick >= 10 && tick % (boss.isEnraged() ? 6 : 9) == 0) {
                for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(24.0), DangerZone::isVictim)) {
                    double angle = boss.random.nextDouble() * Math.PI * 2.0;
                    double distance = boss.random.nextDouble() * 4.0;
                    Vec3 spot = boss.floorBelow(player).add(Math.cos(angle) * distance, 0.0, Math.sin(angle) * distance);
                    boss.warn(spot, 2.3, 26, SPORES, SoundEvents.FUNGUS_BREAK, hit -> {
                        if (boss.strike(hit, 0.6F)) {
                            hit.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1), boss);
                        }
                    });
                }
            }
        }
    }

    /** The whole forest shakes. Jumping over the wave helps. */
    private final class Stomp extends BossAttack {
        private Stomp() {
            super(BossAnimation.SLAM, 46, 80, 4);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 14.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            Rootfather boss = Rootfather.this;
            if (tick == 14 || tick == 26 && boss.isEnraged()) {
                boss.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.5F);
                boss.sendWave(15.0, SPLINTERS, player -> {
                    if (boss.strike(player, 0.9F)) {
                        player.push(0.0, 0.6, 0.0);
                        player.hurtMarked = true;
                    }
                });
            }
        }
    }

    /** Calls its children. */
    private final class Grove extends BossAttack {
        private Grove() {
            super(BossAnimation.ROAR, 40, 360, 3);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return Rootfather.this.level() instanceof ServerLevel level && Rootfather.this.livingHelpers(level) < 2;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            if (tick == 0) {
                Rootfather.this.playSound(ModSounds.ROOTFATHER_ROAR.get(), 2.0F, 1.2F);
            } else if (tick == 20) {
                Rootfather.this.summon(level, ModEntities.SPORELING.get(), 3);
            }
        }
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.ROOTFATHER_ROAR.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CREAKING_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CREAKING_SWAY;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ROOTFATHER_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }
}
