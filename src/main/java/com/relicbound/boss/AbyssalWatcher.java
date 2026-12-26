package com.relicbound.boss;

import com.relicbound.entity.MagicBolt;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Guards the artifacts of mind and time: a giant eye with tentacles. Its gaze can be outrun, and pillars stop it. */
public final class AbyssalWatcher extends CursedBoss {
    private static final double HOVER_HEIGHT = 1.6;

    public AbyssalWatcher(EntityType<? extends AbyssalWatcher> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 240.0)
            .add(Attributes.ATTACK_DAMAGE, 9.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0x4FC8DC;
    }

    /** Drifts around its target, low enough to be reached with a sword. */
    @Override
    protected void keepUp(LivingEntity target, double distance) {
        Vec3 away = this.position().subtract(target.position()).multiply(1.0, 0.0, 1.0);
        Vec3 around = away.normalize().yRot(0.4F).scale(6.0).add(target.getX(), 0.0, target.getZ());
        double floor = this.floorAt(this.getX(), this.getZ(), target.getY());
        Vec3 wanted = new Vec3(around.x, Math.max(floor, Math.min(target.getY(), floor + 3.0)) + HOVER_HEIGHT, around.z);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.82).add(wanted.subtract(this.position()).normalize().scale(this.isEnraged() ? 0.06 : 0.045)));
    }

    /** The ground at a spot, or the given height if that is far away, such as in a cave. */
    private double floorAt(double x, double z, double near) {
        int height = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        return Math.abs(height - near) < 6.0 ? height : near;
    }

    private void slowDown() {
        this.setDeltaMovement(this.getDeltaMovement().scale(0.75));
    }

    @Override
    public void travel(Vec3 input) {
        this.travelFlying(Vec3.ZERO, 0.0F);
    }

    @Override
    protected void checkFallDamage(double fallen, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected List<BossAttack> createAttacks() {
        return List.of(new Gaze(), new Burst(), new Tentacles(), new Maelstrom());
    }

    /** A ray that follows its target slowly. Walls and pillars block it. */
    private final class Gaze extends BossAttack {
        private static final int WIND_UP = 26;
        private static final double LENGTH = 22.0;

        private Vec3 aim = Vec3.ZERO;

        private Gaze() {
            super(BossAnimation.CAST, 90, 70, 5);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            AbyssalWatcher boss = AbyssalWatcher.this;
            boss.slowDown();
            Vec3 eye = boss.getEyePosition();
            Vec3 toward = target.getBoundingBox().getCenter().subtract(eye).normalize();
            if (tick == 0) {
                this.aim = toward;
                boss.playSound(SoundEvents.BEACON_ACTIVATE, 2.0F, 0.6F);
            }
            boolean burning = tick >= WIND_UP;
            this.aim = this.aim.lerp(toward, burning ? boss.isEnraged() ? 0.075 : 0.055 : 0.25).normalize();
            boss.face(eye.add(this.aim.scale(5.0)));
            Vec3 end = level.clip(new ClipContext(eye, eye.add(this.aim.scale(LENGTH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, boss)).getLocation();
            if (tick % 2 == 0) {
                DustParticleOptions ray = new DustParticleOptions(burning ? 0xB8F6FF : 0x2A6F80, burning ? 1.7F : 0.7F);
                double length = eye.distanceTo(end);
                for (double distance = 1.4; distance < length; distance += burning ? 0.4 : 0.8) {
                    Vec3 point = eye.add(this.aim.scale(distance));
                    level.sendParticles(ray, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
                }
            }
            if (burning) {
                if (tick % 12 == 0) {
                    boss.playSound(SoundEvents.GUARDIAN_ATTACK, 1.2F, 0.6F);
                }
                for (Player player : level.players()) {
                    if (DangerZone.isVictim(player) && player.getBoundingBox().inflate(0.25).clip(eye, end).isPresent() && boss.strike(player, 0.6F)) {
                        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 0), boss);
                    }
                }
            }
        }
    }

    /** Rings of bolts in every direction, with gaps to slip through. */
    private final class Burst extends BossAttack {
        private Burst() {
            super(BossAnimation.INVOKE, 52, 60, 5);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            AbyssalWatcher boss = AbyssalWatcher.this;
            boss.slowDown();
            if (tick == 16 || tick == 28 || tick == 40 && boss.isEnraged()) {
                int bolts = boss.isEnraged() ? 14 : 11;
                double drop = (target.getY() + 0.9 - boss.getEyeY()) / Math.max(4.0, boss.distanceTo(target));
                for (int bolt = 0; bolt < bolts; bolt++) {
                    double angle = Math.PI * 2.0 * (bolt + tick * 0.04) / bolts;
                    MagicBolt.shoot(level, boss, MagicBolt.Kind.SOUL, new Vec3(Math.cos(angle), Math.clamp(drop, -0.6, 0.6), Math.sin(angle)), 0.55F,
                        (float) boss.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6F);
                }
                boss.playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 1.5F, 0.6F);
            }
        }
    }

    /** Tentacles reach out of the ground under players, always a step behind whoever keeps moving. */
    private final class Tentacles extends BossAttack {
        private Tentacles() {
            super(BossAnimation.INVOKE, 60, 90, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            AbyssalWatcher boss = AbyssalWatcher.this;
            boss.slowDown();
            if (tick >= 8 && tick % (boss.isEnraged() ? 8 : 12) == 0) {
                for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(24.0), DangerZone::isVictim)) {
                    boss.warn(boss.floorBelow(player), 1.9, 18, ParticleTypes.SQUID_INK, SoundEvents.EVOKER_FANGS_ATTACK, hit -> {
                        if (boss.strike(hit, 0.8F)) {
                            hit.push(0.0, 0.45, 0.0);
                            hit.hurtMarked = true;
                        }
                    });
                }
            }
        }
    }

    /** Enraged: pulls everyone in, then bursts. Sprinting away or hiding behind something helps. */
    private final class Maelstrom extends BossAttack {
        private static final int PULL_TICKS = 50;
        private static final double RANGE = 16.0;

        private Maelstrom() {
            super(BossAnimation.ROAR, 74, 200, 5);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return AbyssalWatcher.this.isEnraged() && distance < RANGE;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            AbyssalWatcher boss = AbyssalWatcher.this;
            boss.setDeltaMovement(Vec3.ZERO);
            if (tick == 0) {
                boss.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.5F, 0.6F);
                Vec3 floor = new Vec3(boss.getX(), boss.floorAt(boss.getX(), boss.getZ(), target.getY()), boss.getZ());
                boss.warn(floor, 5.0, PULL_TICKS + 8, ParticleTypes.SOUL_FIRE_FLAME, SoundEvents.WARDEN_SONIC_BOOM, player -> boss.strike(player, 1.5F));
            }
            if (tick < PULL_TICKS) {
                for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(RANGE), DangerZone::isVictim)) {
                    if (boss.hasLineOfSight(player)) {
                        Vec3 pull = boss.position().subtract(player.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.055);
                        player.push(pull.x, 0.0, pull.z);
                        player.hurtMarked = true;
                    }
                }
                double angle = tick * 0.5;
                double radius = 8.0 * (1.0 - (double) tick / PULL_TICKS) + 1.0;
                for (int arm = 0; arm < 4; arm++) {
                    double around = angle + arm * Math.PI / 2.0;
                    level.sendParticles(ParticleTypes.SCULK_SOUL, boss.getX() + Math.cos(around) * radius, boss.getY() + 0.6, boss.getZ() + Math.sin(around) * radius, 1, 0.1, 0.2, 0.1, 0.0);
                }
            }
        }
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.WATCHER_ROAR.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ELDER_GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WATCHER_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }
}
