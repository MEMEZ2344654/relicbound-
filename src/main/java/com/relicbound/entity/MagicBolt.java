package com.relicbound.entity;

import com.relicbound.Relicbound;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** The magic that dungeon mobs and bosses throw. Slow enough to step aside. It passes through other monsters. */
public final class MagicBolt extends ThrowableProjectile implements ItemSupplier {
    public enum Kind {
        /** Slows. */
        SOUL(0x63D6C2),
        /** Burns. */
        EMBER(0xFF8A3C),
        /** Follows its target a little. */
        ARCANE(0xB98CFF),
        /** Pushes. */
        GALE(0xD6F4FF);

        private final DustParticleOptions trail;

        Kind(int color) {
            this.trail = new DustParticleOptions(color, 1.1F);
        }
    }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(MagicBolt.class, EntityDataSerializers.INT);
    private static final int MAX_TICKS = 100;
    private static final double HOMING = 0.07;

    private float damage;
    private @Nullable LivingEntity target;
    private @Nullable ItemStack look;

    public MagicBolt(EntityType<? extends MagicBolt> type, Level level) {
        super(type, level);
    }

    /** Throws a bolt from the owner's eyes in a direction. */
    public static void shoot(ServerLevel level, LivingEntity owner, Kind kind, Vec3 direction, float speed, float damage) {
        MagicBolt bolt = ModEntities.MAGIC_BOLT.get().create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) {
            return;
        }
        Vec3 start = owner.getEyePosition().add(direction.normalize().scale(owner.getBbWidth() * 0.6)).subtract(0.0, 0.2, 0.0);
        bolt.setPos(start);
        bolt.setOwner(owner);
        bolt.entityData.set(KIND, kind.ordinal());
        bolt.damage = damage;
        bolt.target = owner instanceof Mob mob ? mob.getTarget() : null;
        bolt.shoot(direction.x, direction.y, direction.z, speed, 0.0F);
        level.addFreshEntity(bolt);
    }

    /** From an attacker's eyes to the middle of a target. */
    public static Vec3 aim(LivingEntity from, LivingEntity target) {
        return target.position().add(0.0, target.getBbHeight() * 0.6, 0.0).subtract(from.getEyePosition());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
    }

    private Kind kind() {
        return Kind.values()[Math.floorMod(this.entityData.get(KIND), Kind.values().length)];
    }

    /** No real item, only a model for the renderer. */
    @Override
    public ItemStack getItem() {
        if (this.look == null || this.tickCount < 2) {
            this.look = new ItemStack(Items.FIRE_CHARGE);
            this.look.set(DataComponents.ITEM_MODEL,
                Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "bolt_" + this.kind().name().toLowerCase(Locale.ROOT)));
        }
        return this.look;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            ParticleOptions trail = this.kind().trail;
            for (int count = 0; count < 2; count++) {
                this.level().addParticle(trail, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.0, 0.0);
            }
        } else if (this.tickCount > MAX_TICKS) {
            this.discard();
        } else if (this.kind() == Kind.ARCANE && this.target != null && this.target.isAlive() && this.tickCount < 25) {
            Vec3 motion = this.getDeltaMovement();
            Vec3 wanted = this.target.getBoundingBox().getCenter().subtract(this.position()).normalize().scale(motion.length());
            this.setDeltaMovement(motion.lerp(wanted, HOMING));
            this.needsSync = true;
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !(this.getOwner() instanceof Enemy && entity instanceof Enemy);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (this.level() instanceof ServerLevel level
            && hit.getEntity().hurtServer(level, this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity owner ? owner : null), this.damage)
            && hit.getEntity() instanceof LivingEntity victim) {
            switch (this.kind()) {
                case SOUL -> victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this.getOwner());
                case EMBER -> victim.igniteForSeconds(3.0F);
                case ARCANE -> {
                }
                case GALE -> {
                    Vec3 push = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(0.9);
                    victim.push(push.x, 0.35, push.z);
                    victim.hurtMarked = true;
                }
            }
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(this.kind().trail, this.getX(), this.getY(0.5), this.getZ(), 12, 0.2, 0.2, 0.2, 0.05);
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY(0.5), this.getZ(), 3, 0.1, 0.1, 0.1, 0.02);
            this.playSound(SoundEvents.AMETHYST_BLOCK_BREAK, 0.7F, 1.4F);
            this.discard();
        }
    }
}
