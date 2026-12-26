package com.relicbound.boss;

import com.relicbound.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Boss of the foundry: a walking furnace. It charges blindly, and running into a wall leaves it open for a while. */
public final class CinderforgeColossus extends DungeonBoss {
    private static final int STUN_TICKS = 70;
    private static final float STUNNED_DAMAGE = 1.5F;

    public CinderforgeColossus(EntityType<? extends CinderforgeColossus> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 320.0)
            .add(Attributes.ATTACK_DAMAGE, 11.0)
            .add(Attributes.MOVEMENT_SPEED, 0.23)
            .add(Attributes.ARMOR, 12.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0xFF8A3C;
    }

    @Override
    protected void keepUp(LivingEntity target, double distance) {
        if (distance > 3.5 && !this.isStunned()) {
            this.getNavigation().moveTo(target, this.isEnraged() ? 1.2 : 1.0);
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    protected List<BossAttack> createAttacks() {
        return List.of(new Slam(), new SlagRain(), new Charge(), new FurnaceBreath());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return super.hurtServer(level, source, this.isStunned() ? amount * STUNNED_DAMAGE : amount);
    }

    private void burn(Player player, float factor) {
        if (this.strike(player, factor)) {
            player.igniteForSeconds(3.0F);
        }
    }

    /** Hurts everyone close by and sends a ring across the floor. */
    private final class Slam extends BossAttack {
        private Slam() {
            super(BossAnimation.SLAM, 34, 40, 5);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 7.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            if (tick == 14) {
                ParticleOptions rubble = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState());
                CinderforgeColossus.this.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.0F, 0.5F);
                CinderforgeColossus.this.strikeCone(level, 3.0, -1.0, 1.0F, player -> player.push(0.0, 0.4, 0.0));
                CinderforgeColossus.this.sendWave(12.0, CinderforgeColossus.this.isEnraged() ? ParticleTypes.FLAME : rubble,
                    player -> CinderforgeColossus.this.burn(player, 0.6F));
            }
        }
    }

    /** Glowing slag falls on every player and around them. */
    private final class SlagRain extends BossAttack {
        private SlagRain() {
            super(BossAnimation.INVOKE, 50, 120, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            if (tick == 0) {
                CinderforgeColossus.this.playSound(SoundEvents.BLAZE_SHOOT, 2.0F, 0.5F);
            }
            int interval = CinderforgeColossus.this.isEnraged() ? 7 : 11;
            if (tick >= 14 && tick % interval == 0) {
                for (Player player : level.getEntitiesOfClass(Player.class, CinderforgeColossus.this.getBoundingBox().inflate(24.0), DangerZone::isVictim)) {
                    this.drop(CinderforgeColossus.this.floorBelow(player));
                }
                this.drop(CinderforgeColossus.this.randomSpot());
                this.drop(CinderforgeColossus.this.randomSpot());
            }
        }

        private void drop(Vec3 spot) {
            CinderforgeColossus.this.warn(spot, 2.2, 26, ParticleTypes.LAVA, SoundEvents.GENERIC_EXPLODE.value(), player -> CinderforgeColossus.this.burn(player, 0.7F));
        }
    }

    private final class Charge extends BossAttack {
        private static final int WIND_UP = 22;

        private final Set<UUID> hit = new HashSet<>();
        private Vec3 direction = Vec3.ZERO;

        private Charge() {
            super(BossAnimation.CHARGE, 70, 140, 4);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance > 5.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            CinderforgeColossus boss = CinderforgeColossus.this;
            if (tick < WIND_UP) {
                boss.face(target.position());
                this.direction = target.position().subtract(boss.position()).multiply(1.0, 0.0, 1.0).normalize();
                if (tick == 0) {
                    this.hit.clear();
                    boss.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 0.6F);
                }
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, boss.getX(), boss.getY(0.9), boss.getZ(), 2, 0.4, 0.2, 0.4, 0.02);
                return;
            }
            boss.setDeltaMovement(this.direction.x * 0.62, boss.getDeltaMovement().y, this.direction.z * 0.62);
            level.sendParticles(ParticleTypes.FLAME, boss.getX(), boss.getY() + 0.2, boss.getZ(), 5, 0.6, 0.1, 0.6, 0.02);
            for (Player player : level.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(0.6, 0.0, 0.6), DangerZone::isVictim)) {
                if (this.hit.add(player.getUUID())) {
                    boss.burn(player, 1.2F);
                    player.knockback(1.6, -this.direction.x, -this.direction.z);
                }
            }
            if (tick > WIND_UP + 3 && boss.horizontalCollision) {
                boss.playSound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
                level.sendParticles(ParticleTypes.LAVA, boss.getX(), boss.getY(0.7), boss.getZ(), 25, 0.8, 0.6, 0.8, 0.0);
                boss.stun(STUN_TICKS);
            }
        }
    }

    private final class FurnaceBreath extends BossAttack {
        private static final int WIND_UP = 16;

        private FurnaceBreath() {
            super(BossAnimation.BREATH, 64, 150, 5);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return CinderforgeColossus.this.isEnraged() && distance < 9.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            CinderforgeColossus boss = CinderforgeColossus.this;
            // Turns slowly, so players can run around it.
            Vec3 facing = Vec3.directionFromRotation(0.0F, boss.yBodyRot);
            Vec3 toward = target.position().subtract(boss.position()).multiply(1.0, 0.0, 1.0).normalize();
            boss.face(boss.position().add(facing.lerp(toward, tick < WIND_UP ? 0.3 : 0.05).scale(5.0)));
            if (tick < WIND_UP) {
                return;
            }
            Vec3 mouth = boss.position().add(0.0, boss.getBbHeight() * 0.62, 0.0).add(facing.scale(1.3));
            for (int flame = 0; flame < 14; flame++) {
                Vec3 spread = facing.yRot((boss.random.nextFloat() - 0.5F) * 0.9F).add(0.0, -0.12 + boss.random.nextDouble() * 0.12, 0.0);
                level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 0, spread.x, spread.y, spread.z, 0.45 + boss.random.nextDouble() * 0.25);
            }
            if (tick % 6 == 0) {
                boss.playSound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.5F);
                boss.strikeCone(level, 8.0, 0.75, 0.35F, player -> player.igniteForSeconds(4.0F));
            }
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.2F, 0.5F);
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.COLOSSUS_ROAR.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLASTFURNACE_FIRE_CRACKLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.COLOSSUS_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }
}
