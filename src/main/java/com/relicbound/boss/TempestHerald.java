package com.relicbound.boss;

import com.relicbound.entity.MagicBolt;
import com.relicbound.entity.ModEntities;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Ruler of Skyreach. It fights from the air with a pike, and lets the storm do the rest. */
public final class TempestHerald extends CursedBoss {
    private static final DustParticleOptions SPARKS = new DustParticleOptions(0x9BE8FF, 1.5F);
    private static final double HOVER_HEIGHT = 0.9;
    private static final double ARENA_RADIUS = 18.0;
    private static final int STRIKE_WARNING = 22;

    private final List<Flash> flashes = new ArrayList<>();

    public TempestHerald(EntityType<? extends TempestHerald> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 340.0)
            .add(Attributes.ATTACK_DAMAGE, 12.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.ARMOR, 8.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0x9BE8FF;
    }

    /** Circles its target just above the ground, in reach of a sword. */
    @Override
    protected void keepUp(LivingEntity target, double distance) {
        Vec3 away = this.position().subtract(target.position()).multiply(1.0, 0.0, 1.0);
        Vec3 around = away.normalize().yRot(this.tickCount % 400 < 200 ? 0.5F : -0.5F).scale(5.0).add(this.floorBelow(target)).add(0.0, HOVER_HEIGHT, 0.0);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(around.subtract(this.position()).normalize().scale(this.isEnraged() ? 0.085 : 0.06)));
    }

    @Override
    public void travel(Vec3 input) {
        this.travelFlying(Vec3.ZERO, 0.0F);
    }

    @Override
    protected void checkFallDamage(double fallen, boolean onGround, BlockState state, BlockPos pos) {
    }

    /** Whether it is at the edge of its arena and heads outward. */
    private boolean leavesArena(Vec3 direction) {
        if (this.home() == null) {
            return false;
        }
        Vec3 fromHome = this.position().subtract(Vec3.atCenterOf(this.home())).multiply(1.0, 0.0, 1.0);
        return fromHome.length() > ARENA_RADIUS && fromHome.dot(direction) > 0.0;
    }

    private void slowDown() {
        this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
    }

    @Override
    protected List<BossAttack> createAttacks() {
        return List.of(new Thrust(), new Lightning(), new Gust(), new Feathers(), new EyeOfTheStorm());
    }

    @Override
    protected void onEnraged(ServerLevel level) {
        this.summon(level, ModEntities.GALE_SPRITE.get(), 2);
    }

    /** The marks on the ground do the damage. This is what it looks like. */
    private record Flash(Vec3 spot, int tick) {
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.flashes.removeIf(flash -> {
            if (this.tickCount < flash.tick) {
                return false;
            }
            flash(level, flash.spot);
            return true;
        });
    }

    private static void flash(ServerLevel level, Vec3 spot) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.setPos(spot);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    /** Lightning at a marked spot. */
    private void callLightning(Vec3 spot, double radius, float factor, boolean visible) {
        if (visible) {
            this.flashes.add(new Flash(spot, this.tickCount + STRIKE_WARNING));
        }
        this.warn(spot, radius, STRIKE_WARNING, ParticleTypes.ELECTRIC_SPARK, SoundEvents.TRIDENT_THUNDER.value(), player -> this.strike(player, factor));
    }

    /** Aims for a moment, then crosses the arena in one straight line. */
    private final class Thrust extends BossAttack {
        private static final int WIND_UP = 18;
        private static final int FLIGHT = 14;

        private final Set<UUID> hit = new HashSet<>();
        private Vec3 direction = Vec3.ZERO;

        private Thrust() {
            super(BossAnimation.CHARGE, 44, 40, 6);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TempestHerald boss = TempestHerald.this;
            if (tick == 0) {
                this.hit.clear();
                boss.playSound(SoundEvents.TRIDENT_RETURN, 2.0F, 0.6F);
            }
            if (tick < WIND_UP) {
                boss.slowDown();
                boss.face(target.position());
                this.direction = target.position().subtract(boss.position()).multiply(1.0, 0.0, 1.0).normalize();
                for (double along = 1.0; along < 16.0 && tick % 3 == 0; along += 0.8) {
                    Vec3 point = boss.position().add(this.direction.scale(along));
                    level.sendParticles(SPARKS, point.x, point.y + 0.3, point.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
            } else if (tick < WIND_UP + FLIGHT) {
                if (tick == WIND_UP) {
                    boss.playSound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 2.0F, 0.8F);
                }
                boss.setDeltaMovement(boss.leavesArena(this.direction) ? Vec3.ZERO : this.direction.scale(1.25));
                level.sendParticles(ParticleTypes.CLOUD, boss.getX(), boss.getY(0.5), boss.getZ(), 4, 0.4, 0.6, 0.4, 0.02);
                for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(1.1), DangerZone::isVictim)) {
                    if (this.hit.add(player.getUUID()) && boss.strike(player, 1.3F)) {
                        player.push(this.direction.x * 0.8, 0.5, this.direction.z * 0.8);
                        player.hurtMarked = true;
                    }
                }
            } else {
                boss.setDeltaMovement(boss.getDeltaMovement().scale(0.5));
            }
        }
    }

    /** One bolt after the other, always where someone just stood. */
    private final class Lightning extends BossAttack {
        private Lightning() {
            super(BossAnimation.INVOKE, 90, 80, 5);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TempestHerald boss = TempestHerald.this;
            boss.slowDown();
            int pause = boss.isEnraged() ? 9 : 13;
            if (tick >= 8 && tick < 66 && tick % pause == 0) {
                for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(28.0), DangerZone::isVictim)) {
                    Vec3 spot = boss.floorBelow(player);
                    boss.callLightning(spot, 2.4, 0.9F, true);
                }
            }
        }
    }

    /** A wall of wind. It hardly hurts, but the edge of the arena might be close. */
    private final class Gust extends BossAttack {
        private Gust() {
            super(BossAnimation.BREATH, 48, 90, 4);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 12.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TempestHerald boss = TempestHerald.this;
            boss.slowDown();
            if (tick < 16) {
                boss.face(target.position());
                if (tick == 0) {
                    boss.playSound(SoundEvents.BREEZE_INHALE, 2.5F, 0.6F);
                }
            } else if (tick < 36 && tick % 4 == 0) {
                Vec3 facing = Vec3.directionFromRotation(0.0F, boss.yBodyRot);
                boss.playSound(SoundEvents.BREEZE_SHOOT, 1.5F, 0.6F);
                for (int step = 1; step < 9; step++) {
                    Vec3 point = boss.position().add(facing.scale(step * 1.4));
                    level.sendParticles(ParticleTypes.GUST, point.x, point.y + 0.8, point.z, 1, step * 0.25, 0.3, step * 0.25, 0.0);
                }
                boss.strikeConeWith(level, 13.0, 0.6, player -> {
                    if (tick == 16) {
                        boss.strike(player, 0.4F);
                    }
                    player.push(facing.x * 0.38, 0.06, facing.z * 0.38);
                    player.hurtMarked = true;
                });
            }
        }
    }

    /** Rings of cutting wind in all directions. */
    private final class Feathers extends BossAttack {
        private Feathers() {
            super(BossAnimation.CAST, 50, 60, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TempestHerald boss = TempestHerald.this;
            boss.slowDown();
            boss.face(target.position());
            if (tick == 14 || tick == 26 || tick == 38) {
                int side = boss.isEnraged() ? 4 : 3;
                Vec3 aim = MagicBolt.aim(boss, target);
                for (int bolt = -side; bolt <= side; bolt++) {
                    MagicBolt.shoot(level, boss, MagicBolt.Kind.GALE, aim.yRot((bolt + (tick == 26 ? 0.5F : 0.0F)) * 0.22F), 0.75F, (float) boss.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F);
                }
                boss.playSound(SoundEvents.BREEZE_SHOOT, 1.8F, 1.0F);
            }
        }
    }

    /** Enraged: rings of lightning close in from outside. The gaps between two rings are safe. */
    private final class EyeOfTheStorm extends BossAttack {
        private EyeOfTheStorm() {
            super(BossAnimation.ROAR, 84, 260, 6);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return TempestHerald.this.isEnraged();
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TempestHerald boss = TempestHerald.this;
            boss.setDeltaMovement(Vec3.ZERO);
            if (tick == 0) {
                boss.playSound(ModSounds.HERALD_ROAR.get(), 3.0F, 1.2F);
            }
            if (tick % 14 == 6 && tick < 60) {
                double radius = 15.0 - tick / 14 * 3.4;
                int bolts = (int) (radius * 1.7);
                Vec3 floor = boss.floorBelow(target);
                for (int bolt = 0; bolt < bolts; bolt++) {
                    double angle = Math.PI * 2.0 * bolt / bolts;
                    Vec3 spot = new Vec3(boss.getX() + Math.cos(angle) * radius, floor.y, boss.getZ() + Math.sin(angle) * radius);
                    boss.callLightning(spot, 1.7, 1.0F, bolt % 7 == 0);
                }
            }
        }
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.HERALD_ROAR.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BREEZE_IDLE_AIR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BREEZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.HERALD_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }
}
