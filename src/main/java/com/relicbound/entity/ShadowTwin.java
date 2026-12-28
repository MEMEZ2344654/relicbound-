package com.relicbound.entity;

import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.progression.Progression;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * The shadow of one player, who has to face it alone. It steps behind them and hides between images of itself. In the light of
 * torches it fades, and nothing can touch it.
 */
public final class ShadowTwin extends Monster {
    private static final EntityDataAccessor<Integer> MODEL = SynchedEntityData.defineId(ShadowTwin.class, EntityDataSerializers.INT);
    private static final int BRIGHT = 7;
    private static final int STEP_TICKS = 110;
    private static final int IMAGES = 3;
    private static final float HEALTH_FACTOR = 10.0F;

    private ServerPlayer original;
    private boolean image;
    private int splits;
    private int stepIn = STEP_TICKS;
    private final List<ShadowTwin> images = new ArrayList<>();

    public ShadowTwin(EntityType<? extends ShadowTwin> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL, -1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 200.0)
            .add(Attributes.ATTACK_DAMAGE, 12.0)
            .add(Attributes.MOVEMENT_SPEED, 0.31)
            .add(Attributes.ARMOR, 10.0)
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
            .add(Attributes.FOLLOW_RANGE, 64.0);
    }

    /** Takes on the shape and the strength of a player. */
    public void mirror(ServerPlayer player, boolean asImage) {
        this.original = player;
        this.image = asImage;
        this.entityData.set(MODEL, player.getId());
        this.setCustomName(player.getName());
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(asImage ? 1.0 : player.getMaxHealth() * HEALTH_FACTOR + 100.0);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(asImage ? 4.0 : 9.0 + 0.14 * Progression.get(player).threat());
        this.setHealth(this.getMaxHealth());
        // Only the looks of the weapon. What makes it special belongs to the player.
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(player.getMainHandItem().getItem()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setPersistenceRequired();
        this.setTarget(player);
    }

    /** The entity number of the player it looks like. */
    public int modelId() {
        return this.entityData.get(MODEL);
    }

    /** Whether it is too bright for it to be touched. */
    public boolean isFaded() {
        return this.level().getBrightness(LightLayer.BLOCK, this.blockPosition()) > BRIGHT;
    }

    public void dismissImages() {
        this.images.forEach(ShadowTwin::discard);
        this.images.clear();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.original == null || this.original.isRemoved() || !this.original.isAlive() || this.original.level() != level) {
            this.discard();
            return;
        }
        this.setTarget(this.original);
        if (this.tickCount % 4 == 0) {
            level.sendParticles(ModParticles.of(PrimordialElement.DARK), this.getX(), this.getY(0.4), this.getZ(), this.isFaded() ? 6 : 2, 0.3, 0.5, 0.3, 0.01);
        }
        if (--this.stepIn <= 0) {
            this.stepIn = STEP_TICKS - 20 * this.splits + this.random.nextInt(30);
            this.stepBehind(level);
        }
        float health = this.getHealth() / this.getMaxHealth();
        if (!this.image && (this.splits == 0 && health < 0.7F || this.splits == 1 && health < 0.35F)) {
            this.splits++;
            this.split(level);
        }
    }

    private void stepBehind(ServerLevel level) {
        Vec3 behind = this.original.position().subtract(Vec3.directionFromRotation(0.0F, this.original.getYRot()).scale(1.8));
        level.sendParticles(ModParticles.of(PrimordialElement.DARK), this.getX(), this.getY(0.5), this.getZ(), 20, 0.3, 0.7, 0.3, 0.05);
        if (level.getBrightness(LightLayer.BLOCK, BlockPos.containing(behind)) <= BRIGHT && this.randomTeleport(behind.x, behind.y, behind.z, false)) {
            this.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.6F, 0.5F);
        }
    }

    private void split(ServerLevel level) {
        this.dismissImages();
        for (int count = 0; count < IMAGES; count++) {
            ShadowTwin copy = ModEntities.SHADOW_TWIN.get().create(level, EntitySpawnReason.TRIGGERED);
            if (copy != null) {
                copy.snapTo(this.position(), this.getYRot(), 0.0F);
                copy.mirror(this.original, true);
                copy.stepIn = 10 + 15 * count;
                level.addFreshEntity(copy);
                this.images.add(copy);
            }
        }
        this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.5F, 0.6F);
        this.stepIn = 5;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Only the one it belongs to can end it. Nobody can in the light.
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (this.isFaded() || source.getEntity() != this.original)) {
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.dismissImages();
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target == this.original && super.canAttack(target);
    }

    @Override
    protected boolean shouldDropLoot(ServerLevel level) {
        return false;
    }

    @Override
    public boolean shouldShowName() {
        return true;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }
}
