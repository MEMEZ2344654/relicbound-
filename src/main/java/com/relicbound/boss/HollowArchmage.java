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

/** Boss of the sanctum: an empty robe full of magic. Its living books shield it, so they have to fall first. */
public final class HollowArchmage extends DungeonBoss {
    private static final int SHIELD_TOMES = 3;
    /** The shield fades on its own at some point, in case a book got lost. */
    private static final int MAX_WARD_TICKS = 20 * 60;

    /** Whether the books called at half health still protect it. */
    private boolean warded;
    private int wardEnds;

    public HollowArchmage(EntityType<? extends HollowArchmage> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 280.0)
            .add(Attributes.ATTACK_DAMAGE, 11.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public int color() {
        return 0xB98CFF;
    }

    /** Floats around the target at a distance, at the height of its feet. */
    @Override
    protected void keepUp(LivingEntity target, double distance) {
        Vec3 away = this.position().subtract(target.position()).multiply(1.0, 0.0, 1.0);
        Vec3 around = away.normalize().yRot(0.35F).scale(8.0).add(this.floorBelow(target)).add(0.0, 0.4, 0.0);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(around.subtract(this.position()).normalize().scale(this.isEnraged() ? 0.055 : 0.04)));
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
        return List.of(new Volley(), new Blink(), new FallingStars(), new Beams());
    }

    @Override
    protected void onEnraged(ServerLevel level) {
        this.summon(level, ModEntities.LIVING_TOME.get(), SHIELD_TOMES);
        this.warded = true;
        this.wardEnds = this.tickCount + MAX_WARD_TICKS;
        level.players().stream().filter(player -> player.distanceTo(this) < 40.0F)
            .forEach(player -> player.displayClientMessage(Component.translatable("entity.relicbound.hollow_archmage.warded"), true));
    }

    @Override
    protected boolean isShielded() {
        return super.isShielded() || this.warded;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.warded && this.tickCount % 4 == 0) {
            if (this.livingHelpers(level) == 0 || this.tickCount > this.wardEnds) {
                this.warded = false;
                this.playSound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(0.5), this.getZ(), 50, 0.5, 0.8, 0.5, 0.15);
                this.stun(60);
            } else {
                DustParticleOptions dust = new DustParticleOptions(0xE0C8FF, 1.4F);
                for (double height = 0.2; height < this.getBbHeight() + 0.4; height += 0.6) {
                    double share = height / (this.getBbHeight() + 0.4) * 2.0 - 1.0;
                    DangerZone.ring(level, dust, this.position(), 1.6 * Math.sqrt(Math.max(0.1, 1.0 - share * share)), height);
                }
            }
        }
    }

    /** Fans of bolts that turn after their target. */
    private final class Volley extends BossAttack {
        private Volley() {
            super(BossAnimation.CAST, 46, 20, 6);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            HollowArchmage boss = HollowArchmage.this;
            boss.setDeltaMovement(boss.getDeltaMovement().scale(0.7));
            boss.face(target.position());
            if (tick >= 14 && tick % 10 == 4) {
                int side = boss.isEnraged() ? 2 : 1;
                Vec3 aim = MagicBolt.aim(boss, target);
                for (int bolt = -side; bolt <= side; bolt++) {
                    MagicBolt.shoot(level, boss, MagicBolt.Kind.ARCANE, aim.yRot(bolt * 0.28F), 0.6F, (float) boss.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.55F);
                }
                boss.playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 1.5F, 0.8F);
            }
        }
    }

    /** Vanishes and leaves an explosion where it stood. */
    private final class Blink extends BossAttack {
        private Blink() {
            super(BossAnimation.INVOKE, 14, 100, 4);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return distance < 6.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            HollowArchmage boss = HollowArchmage.this;
            if (tick != 8) {
                return;
            }
            Vec3 old = boss.floorBelow(boss);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, boss.getX(), boss.getY(0.5), boss.getZ(), 60, 0.4, 0.9, 0.4, 0.1);
            for (int tries = 0; tries < 20; tries++) {
                Vec3 spot = boss.randomSpot().add(0.0, 0.4, 0.0);
                if (spot.distanceTo(target.position()) > 7.0 && level.noCollision(boss, boss.getBoundingBox().move(spot.subtract(boss.position())))) {
                    boss.teleportTo(spot.x, spot.y, spot.z);
                    boss.setDeltaMovement(Vec3.ZERO);
                    break;
                }
            }
            boss.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 2.0F, 0.7F);
            boss.warn(old, 3.5, 20, ParticleTypes.WITCH, SoundEvents.GENERIC_EXPLODE.value(), player -> boss.strike(player, 0.9F));
        }
    }

    private final class FallingStars extends BossAttack {
        private FallingStars() {
            super(BossAnimation.INVOKE, 56, 120, 4);
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            HollowArchmage boss = HollowArchmage.this;
            boss.setDeltaMovement(boss.getDeltaMovement().scale(0.8));
            if (tick == 0) {
                boss.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 0.7F);
            }
            if (tick >= 10 && tick % (boss.isEnraged() ? 5 : 8) == 0) {
                boolean aimed = tick % 3 == 0;
                boss.warn(aimed ? boss.floorBelow(target) : boss.randomSpot(), 2.4, 24, ParticleTypes.END_ROD, SoundEvents.AMETHYST_CLUSTER_BREAK, player -> boss.strike(player, 0.8F));
                boss.warn(boss.randomSpot(), 2.4, 24, ParticleTypes.END_ROD, SoundEvents.AMETHYST_CLUSTER_BREAK, player -> boss.strike(player, 0.8F));
            }
        }
    }

    /** Beams that turn around the boss like the hands of a clock. */
    private final class Beams extends BossAttack {
        private static final int WIND_UP = 24;
        private static final double LENGTH = 15.0;

        private double angle;

        private Beams() {
            super(BossAnimation.CAST, 110, 200, 4);
        }

        @Override
        protected boolean canUse(LivingEntity target, double distance) {
            return HollowArchmage.this.isEnraged() && distance < 13.0;
        }

        @Override
        protected void tick(ServerLevel level, LivingEntity target, int tick) {
            HollowArchmage boss = HollowArchmage.this;
            boss.setDeltaMovement(Vec3.ZERO);
            if (tick == 0) {
                Vec3 toward = target.position().subtract(boss.position());
                // Starts beside the target, never on it.
                this.angle = Math.atan2(toward.z, toward.x) + 0.8;
                boss.playSound(SoundEvents.BEACON_POWER_SELECT, 2.0F, 0.6F);
            }
            boolean burning = tick >= WIND_UP;
            if (burning) {
                this.angle += 0.026;
            }
            DustParticleOptions dust = new DustParticleOptions(burning ? 0xD9A8FF : 0x6A4A9A, burning ? 1.6F : 0.7F);
            Vec3 center = boss.floorBelow(boss).add(0.0, 0.9, 0.0);
            for (int beam = 0; beam < 3; beam++) {
                double beamAngle = this.angle + beam * Math.PI * 2.0 / 3.0;
                Vec3 direction = new Vec3(Math.cos(beamAngle), 0.0, Math.sin(beamAngle));
                if (tick % 2 == 0) {
                    for (double distance = 1.0; distance < LENGTH; distance += burning ? 0.45 : 0.9) {
                        Vec3 point = center.add(direction.scale(distance));
                        level.sendParticles(dust, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
                    }
                }
                if (burning) {
                    boss.face(boss.position().add(new Vec3(Math.cos(this.angle), 0.0, Math.sin(this.angle)).scale(4.0)));
                    this.burn(level, center, direction);
                }
            }
            if (burning && tick % 10 == 0) {
                boss.playSound(SoundEvents.GUARDIAN_ATTACK, 1.0F, 0.7F);
            }
        }

        private void burn(ServerLevel level, Vec3 center, Vec3 direction) {
            for (Player player : level.players()) {
                Vec3 offset = player.position().subtract(center).multiply(1.0, 0.0, 1.0);
                double along = offset.dot(direction);
                if (DangerZone.isVictim(player) && along > 0.5 && along < LENGTH && offset.subtract(direction.scale(along)).length() < 0.6
                    && player.getY() < center.y + 0.1 && player.getY() > center.y - 2.0) {
                    HollowArchmage.this.strike(player, 0.7F);
                }
            }
        }
    }

    @Override
    protected SoundEvent roarSound() {
        return ModSounds.ARCHMAGE_ROAR.get();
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
        return ModSounds.ARCHMAGE_ROAR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }
}
