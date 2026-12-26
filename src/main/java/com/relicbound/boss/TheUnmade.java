package com.relicbound.boss;

import com.relicbound.entity.MagicBolt;
import com.relicbound.entity.ModEntities;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Ruler of the Umbral Expanse, and the last boss of the mod. It has three phases: at half health it calls for help, and
 * at a quarter it starts to take the arena apart.
 */
public final class TheUnmade extends CursedBoss {
    private static final DustParticleOptions VOID = new DustParticleOptions(0x8A2BE2, 1.7F);
    private static final DustParticleOptions SHELTER = new DustParticleOptions(0x9DFFC8, 1.6F);
    private static final float LAST_PHASE = 0.25F;

    private boolean falling;

    public TheUnmade(EntityType<? extends TheUnmade> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 480.0)
            .add(Attributes.ATTACK_DAMAGE, 14.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.ARMOR, 10.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.STEP_HEIGHT, 1.5)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0xB46BFF;
    }

    private boolean isFalling() {
        return this.getHealth() < this.getMaxHealth() * LAST_PHASE;
    }

    @Override
    protected void keepUp(LivingEntity target, double distance) {
        if (distance > 3.2) {
            this.getNavigation().moveTo(target, this.isEnraged() ? 1.25 : 1.0);
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!this.falling && this.isEnraged() && this.isFalling()) {
            this.falling = true;
            this.playSound(ModSounds.UNMADE_ROAR.get(), 4.0F, 0.6F);
            level.players().stream().filter(player -> player.distanceTo(this) < 48.0F)
                .forEach(player -> player.displayClientMessage(Component.translatable("entity.relicbound.the_unmade.falling").withColor(this.color()), true));
        }
    }

    @Override
    protected List<BossAttack> createAttacks() {
        return List.of(new Rend(), new Step(), new Ripples(), new Spiral(), new Rifts(), new Collapse());
    }

    @Override
    protected void onEnraged(ServerLevel level) {
        this.summon(level, ModEntities.UMBRAL_HUSK.get(), 3);
    }

    /** Two heavy strikes, one after the other. */
    private final class Rend extends BossAttack {
        private Rend() {
            super(BossAnimation.CLAWS, 46, 8, 6);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 6.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TheUnmade boss = TheUnmade.this;
            if (tick % 12 < 6) {
                boss.face(target.position());
            }
            if (tick == 12 || tick == 24 || tick == 36 && boss.isEnraged()) {
                Vec3 facing = Vec3.directionFromRotation(0.0F, boss.yBodyRot);
                boss.setDeltaMovement(facing.x * 0.5, boss.getDeltaMovement().y, facing.z * 0.5);
                Vec3 front = boss.position().add(facing.scale(2.8));
                level.sendParticles(VOID, front.x, front.y + 1.6, front.z, 40, 1.2, 0.9, 1.2, 0.0);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y + 1.5, front.z, 5, 1.0, 0.4, 1.0, 0.0);
                boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
                boss.strikeCone(level, 3.8, 0.2, 0.85F, player -> {
                });
            }
        }
    }

    /** Vanishes, and comes back on top of someone. The mark shows where. */
    private final class Step extends BossAttack {
        private static final int ARRIVAL = 26;

        private Vec3 goal = Vec3.ZERO;

        private Step() {
            super(BossAnimation.INVOKE, 48, 90, 5);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TheUnmade boss = TheUnmade.this;
            if (tick == 6) {
                this.goal = boss.floorBelow(target);
                boss.playSound(SoundEvents.ENDERMAN_TELEPORT, 2.0F, 0.4F);
                boss.warn(this.goal, 3.6, ARRIVAL - 6, ParticleTypes.REVERSE_PORTAL, SoundEvents.WARDEN_SONIC_BOOM, player -> {
                    if (boss.strike(player, 1.2F)) {
                        player.push(0.0, 0.6, 0.0);
                        player.hurtMarked = true;
                    }
                });
            } else if (tick == ARRIVAL) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, boss.getX(), boss.getY(0.5), boss.getZ(), 60, 0.6, 1.4, 0.6, 0.1);
                // Not if the spot has filled up in the meantime.
                if (level.noCollision(boss, boss.getBoundingBox().move(this.goal.subtract(boss.position())).deflate(0.1))) {
                    boss.teleportTo(this.goal.x, this.goal.y, this.goal.z);
                }
                boss.resetFallDistance();
            }
        }
    }

    /** Waves that run through the floor, one behind the other. */
    private final class Ripples extends BossAttack {
        private Ripples() {
            super(BossAnimation.SLAM, 60, 90, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TheUnmade boss = TheUnmade.this;
            if (tick == 14 || tick == 30 || tick == 46 && boss.isEnraged()) {
                boss.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.4F);
                boss.sendWave(17.0, VOID, player -> boss.strike(player, 0.8F));
            }
        }
    }

    /** Bolts in turning arms, thin enough to walk between. */
    private final class Spiral extends BossAttack {
        private Spiral() {
            super(BossAnimation.CAST, 74, 80, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TheUnmade boss = TheUnmade.this;
            if (tick >= 12 && tick % 4 == 0 && tick < 68) {
                int arms = boss.isEnraged() ? 4 : 3;
                double drop = (target.getY() + 0.9 - boss.getEyeY()) / Math.max(5.0, boss.distanceTo(target));
                for (int arm = 0; arm < arms; arm++) {
                    double angle = Math.PI * 2.0 * arm / arms + tick * 0.09;
                    MagicBolt.shoot(level, boss, MagicBolt.Kind.SOUL, new Vec3(Math.cos(angle), Math.clamp(drop, -0.7, 0.4), Math.sin(angle)), 0.6F,
                        (float) boss.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F);
                }
                boss.playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 1.0F, 0.5F);
            }
        }
    }

    /** The floor opens in many places at once. */
    private final class Rifts extends BossAttack {
        private Rifts() {
            super(BossAnimation.INVOKE, 64, 110, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TheUnmade boss = TheUnmade.this;
            if (tick >= 10 && tick <= 46 && tick % 12 == 10) {
                double floor = boss.floorBelow(target).y;
                Vec3 center = boss.center();
                int rifts = boss.isFalling() ? 12 : boss.isEnraged() ? 9 : 7;
                for (int rift = 0; rift < rifts; rift++) {
                    double angle = boss.random.nextDouble() * Math.PI * 2.0;
                    double distance = Math.sqrt(boss.random.nextDouble()) * 14.0;
                    Vec3 spot = rift == 0 ? boss.floorBelow(target) : new Vec3(center.x + Math.cos(angle) * distance, floor, center.z + Math.sin(angle) * distance);
                    boss.warn(spot, 2.6, 24, ParticleTypes.SCULK_SOUL, SoundEvents.SCULK_CATALYST_BREAK, player -> {
                        if (boss.strike(player, 0.8F)) {
                            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0), boss);
                        }
                    });
                }
            }
        }
    }

    private Vec3 center() {
        BlockPos home = this.home();
        return home == null ? this.position() : Vec3.atBottomCenterOf(home);
    }

    /** Last phase: everything falls apart, except for a few circles of green light. */
    private final class Collapse extends BossAttack {
        private static final int WARNING = 74;
        private static final double SHELTER_RADIUS = 2.6;
        private static final double RANGE = 26.0;

        private final List<Vec3> shelters = new ArrayList<>();

        private Collapse() {
            super(BossAnimation.ROAR, 100, 240, 12);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return TheUnmade.this.isFalling();
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            TheUnmade boss = TheUnmade.this;
            if (tick == 0) {
                this.shelters.clear();
                double turn = boss.random.nextDouble() * Math.PI * 2.0;
                double floor = boss.floorBelow(target).y;
                for (int shelter = 0; shelter < 3; shelter++) {
                    double angle = turn + Math.PI * 2.0 * shelter / 3.0;
                    this.shelters.add(new Vec3(boss.center().x + Math.cos(angle) * 9.0, floor, boss.center().z + Math.sin(angle) * 9.0));
                }
                boss.playSound(ModSounds.UNMADE_ROAR.get(), 4.0F, 0.8F);
                level.players().stream().filter(player -> player.distanceTo(boss) < RANGE)
                    .forEach(player -> player.displayClientMessage(Component.translatable("entity.relicbound.the_unmade.collapse").withColor(0x9DFFC8), true));
            }
            if (tick < WARNING) {
                if (tick % 4 == 0) {
                    this.shelters.forEach(shelter -> {
                        DangerZone.ring(level, SHELTER, shelter, SHELTER_RADIUS, 0.2);
                        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, shelter.x, shelter.y + 1.0, shelter.z, 4, 1.0, 0.8, 1.0, 0.0);
                    });
                    double radius = 2.0 + tick * 0.25;
                    DangerZone.ring(level, VOID, new Vec3(boss.getX(), boss.getY(), boss.getZ()), radius, 0.3);
                }
            } else if (tick == WARNING) {
                level.playSound(null, boss.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, boss.getSoundSource(), 4.0F, 0.5F);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, boss.getX(), boss.getY() + 0.5, boss.getZ(), 500, 9.0, 1.0, 9.0, 0.3);
                for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(RANGE), DangerZone::isVictim)) {
                    boolean sheltered = this.shelters.stream().anyMatch(shelter -> player.position().subtract(shelter).horizontalDistance() <= SHELTER_RADIUS + 0.4);
                    if (!sheltered) {
                        boss.strike(player, 2.4F);
                    }
                }
            }
        }
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.UNMADE_ROAR.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UNMADE_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }
}
