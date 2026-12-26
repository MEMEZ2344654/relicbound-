package com.relicbound.boss;

import com.relicbound.entity.DungeonMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Base of all dungeon bosses. It chooses attacks, runs them one at a time, and makes the boss enraged at half health.
 * Subclasses only describe their attacks and how they keep up with their target.
 *
 * <p>Every attack announces itself, with an animation or a mark on the floor, before it hurts.
 */
public abstract class DungeonBoss extends Monster {
    private static final EntityDataAccessor<Integer> ANIMATION = SynchedEntityData.defineId(DungeonBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENRAGED = SynchedEntityData.defineId(DungeonBoss.class, EntityDataSerializers.BOOLEAN);

    private static final int REST_TICKS = 24;
    private static final int ENRAGED_REST_TICKS = 12;
    private static final int ROAR_TICKS = 45;
    private static final int RETARGET_TICKS = 160;
    /** No single hit takes more than this share of a boss's health, so no weapon can skip the fight. */
    private static final float MAX_HIT = 0.12F;

    private final List<BossAttack> attacks = new ArrayList<>();
    private final List<DangerZone> zones = new ArrayList<>();
    private final List<Shockwave> waves = new ArrayList<>();
    private final List<UUID> helpers = new ArrayList<>();
    private @Nullable BossAttack current;
    private int attackTick;
    private int restTicks = REST_TICKS * 2;
    private int roarTicks;
    private @Nullable AABB arena;
    /** On clients, ticks since the animation changed. */
    private int animationTicks;

    protected DungeonBoss(EntityType<? extends DungeonBoss> type, Level level) {
        super(type, level);
        this.xpReward = 100;
    }

    protected abstract List<BossAttack> createAttacks();

    /** Called every tick between attacks and during attacks that allow walking. */
    protected abstract void keepUp(LivingEntity target, double distance);

    protected abstract SoundEvent roarSound();

    /** The boss's color, used for its health bar and the marks of its attacks. */
    public abstract int color();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANIMATION, 0);
        builder.define(ENRAGED, false);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    /** Keeps the boss inside its room. */
    public void setArena(AABB newArena) {
        this.arena = newArena;
    }

    public boolean isEnraged() {
        return this.entityData.get(ENRAGED);
    }

    public BossAnimation animation() {
        return BossAnimation.values()[Math.floorMod(this.entityData.get(ANIMATION), BossAnimation.values().length)];
    }

    public float animationTime(float partialTick) {
        return this.animationTicks + partialTick;
    }

    private void animate(BossAnimation animation) {
        this.entityData.set(ANIMATION, animation.ordinal());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (ANIMATION.equals(accessor)) {
            this.animationTicks = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.animationTicks++;
    }

    // --- Choosing and running attacks ------------------------------------------------------------------------------

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.zones.removeIf(zone -> zone.tick(level));
        this.waves.removeIf(wave -> wave.tick(level));
        this.stayInArena();
        if (this.roarTicks > 0) {
            this.getNavigation().stop();
            if (--this.roarTicks == 0) {
                this.animate(BossAnimation.NONE);
                this.onEnraged(level);
            }
            return;
        }
        if (!this.isEnraged() && this.getHealth() < this.getMaxHealth() / 2.0F) {
            this.enrage(level);
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target instanceof Player player && !DangerZone.isVictim(player)) {
            this.endAttack();
            this.setTarget(level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 40.0, true));
            return;
        }
        if (this.tickCount % RETARGET_TICKS == 0) {
            this.retarget(level);
        }
        double distance = this.distanceTo(target);
        if (this.current != null) {
            this.current.tick(level, target, this.attackTick);
            // The attack may have ended itself.
            if (this.current != null && ++this.attackTick >= this.current.durationTicks()) {
                this.endAttack();
            }
            return;
        }
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.keepUp(target, distance);
        if (--this.restTicks <= 0) {
            this.chooseAttack(target, distance);
        }
    }

    private void chooseAttack(LivingEntity target, double distance) {
        if (this.attacks.isEmpty()) {
            this.attacks.addAll(this.createAttacks());
        }
        List<BossAttack> usable = this.attacks.stream().filter(attack -> attack.isReady(this.tickCount) && attack.canUse(target, distance)).toList();
        int roll = usable.isEmpty() ? 0 : this.random.nextInt(usable.stream().mapToInt(BossAttack::weight).sum());
        for (BossAttack attack : usable) {
            roll -= attack.weight();
            if (roll < 0) {
                this.current = attack;
                this.attackTick = 0;
                attack.startCooldown(this.tickCount);
                this.getNavigation().stop();
                this.animate(attack.animation());
                return;
            }
        }
    }

    protected final void endAttack() {
        if (this.current != null) {
            this.current = null;
            this.restTicks = this.isEnraged() ? ENRAGED_REST_TICKS : REST_TICKS;
            this.animate(BossAnimation.NONE);
        }
    }

    /** Ends the attack and leaves the boss open to attacks for a while. */
    protected final void stun(int ticks) {
        this.endAttack();
        this.restTicks = ticks;
        this.animate(BossAnimation.STUNNED);
    }

    protected final boolean isStunned() {
        return this.animation() == BossAnimation.STUNNED && this.current == null;
    }

    private void retarget(ServerLevel level) {
        List<Player> near = new ArrayList<>(level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), DangerZone::isVictim));
        if (!near.isEmpty()) {
            this.setTarget(near.get(this.random.nextInt(near.size())));
        }
    }

    private void enrage(ServerLevel level) {
        this.endAttack();
        this.entityData.set(ENRAGED, true);
        this.roarTicks = ROAR_TICKS;
        this.animate(BossAnimation.ROAR);
        level.playSound(null, this.blockPosition(), this.roarSound(), this.getSoundSource(), 3.0F, 0.8F);
    }

    /** Called after the roar at half health. */
    protected void onEnraged(ServerLevel level) {
    }

    private void stayInArena() {
        if (this.arena != null && this.tickCount % 20 == 0 && !this.arena.inflate(1.0).contains(this.position())) {
            Vec3 center = this.arena.getBottomCenter();
            this.teleportTo(center.x, center.y, center.z);
        }
    }

    // --- Tools for attacks -----------------------------------------------------------------------------------------

    protected final boolean strike(Player player, float factor) {
        return this.level() instanceof ServerLevel level
            && player.hurtServer(level, this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * factor);
    }

    /** Hits everyone in front of the boss. */
    protected final void strikeCone(ServerLevel level, double range, double minDot, float factor, Consumer<Player> effect) {
        this.strikeConeWith(level, range, minDot, player -> {
            if (this.strike(player, factor)) {
                effect.accept(player);
            }
        });
    }

    /** Leaves it to the attack how everyone in front of the boss is hit. */
    protected final void strikeConeWith(ServerLevel level, double range, double minDot, Consumer<Player> hit) {
        Vec3 facing = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(range, 1.5, range), DangerZone::isVictim)) {
            Vec3 toward = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            if (toward.length() - this.getBbWidth() / 2.0 < range && (toward.length() < 1.5 || toward.normalize().dot(facing) > minDot)) {
                hit.accept(player);
            }
        }
    }

    protected final void warn(Vec3 center, double radius, int warningTicks, ParticleOptions burst, SoundEvent sound, Consumer<Player> effect) {
        this.zones.add(new DangerZone(center, radius, warningTicks, this.color(), burst, sound, effect));
    }

    protected final void sendWave(double maxRadius, ParticleOptions particle, Consumer<Player> effect) {
        this.waves.add(new Shockwave(this.position(), maxRadius, particle, effect));
    }

    /** Turns the whole body, so that an attack goes where the boss looks. */
    protected final void face(Vec3 point) {
        Vec3 toward = point.subtract(this.position());
        float yaw = (float) Math.toDegrees(Math.atan2(-toward.x, toward.z));
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    /** A random spot on the floor within the arena, or near the boss if it has none. */
    protected final Vec3 randomSpot() {
        AABB area = this.arena != null ? this.arena.inflate(-2.0, 0.0, -2.0) : this.getBoundingBox().inflate(10.0, 0.0, 10.0);
        return new Vec3(area.minX + this.random.nextDouble() * area.getXsize(), area.minY, area.minZ + this.random.nextDouble() * area.getZsize());
    }

    /** Floor height at the feet of a player, even if they are in the air. */
    protected final Vec3 floorBelow(LivingEntity entity) {
        if (this.arena != null) {
            return new Vec3(entity.getX(), this.arena.minY, entity.getZ());
        }
        Vec3 feet = entity.position().add(0.0, 0.2, 0.0);
        return this.level().clip(new ClipContext(feet, feet.subtract(0.0, 6.0, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getLocation();
    }

    protected final void summon(ServerLevel level, EntityType<? extends Mob> type, int count) {
        // Helpers grow with the boss, whose own strength already depends on the difficulty.
        float power = (float) (this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) / this.baseDamage());
        for (int helper = 0; helper < count; helper++) {
            double angle = Math.PI * 2.0 * helper / count;
            BlockPos pos = BlockPos.containing(this.getX() + Math.cos(angle) * 3.5, this.getY(), this.getZ() + Math.sin(angle) * 3.5);
            Mob mob = DungeonMobs.spawn(level, type, level.isEmptyBlock(pos) ? pos : this.blockPosition(), power, power, false);
            if (mob != null) {
                mob.setTarget(this.getTarget());
                this.helpers.add(mob.getUUID());
            }
        }
    }

    protected final int livingHelpers(ServerLevel level) {
        this.helpers.removeIf(id -> !(level.getEntity(id) instanceof LivingEntity helper) || !helper.isAlive());
        return this.helpers.size();
    }

    /** Damage on the easiest difficulty. */
    @SuppressWarnings("unchecked")
    private double baseDamage() {
        return DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) this.getType()).getBaseValue(Attributes.ATTACK_DAMAGE);
    }

    // --- Being a boss ----------------------------------------------------------------------------------------------

    /** Whether nothing can hurt the boss right now. */
    protected boolean isShielded() {
        return this.roarTicks > 0;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, source, amount);
        }
        if (this.isShielded()) {
            if (source.getEntity() instanceof Player) {
                level.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), this.getSoundSource(), 0.8F, 0.6F);
            }
            return false;
        }
        return super.hurtServer(level, source, Math.min(amount, this.getMaxHealth() * MAX_HIT));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassengers) {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
