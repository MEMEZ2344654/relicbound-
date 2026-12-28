package com.relicbound.race.ability;

import com.relicbound.ability.Ability;
import com.relicbound.race.BeastForms;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** An active ability of a race. What it does is given as a function, built from the tools below. */
public final class RacialAbility extends Ability {
    /** @see Ability#activate */
    @FunctionalInterface
    interface Action {
        boolean run(ServerPlayer player, int power);
    }

    private final Action action;
    private final BeastForms.Form form;
    private final float drainPerSecond;
    private final Breaths.@Nullable Breath breath;

    RacialAbility(String name, int cooldownSeconds, Action action) {
        super(name, cooldownSeconds);
        this.action = action;
        this.form = BeastForms.Form.NONE;
        this.drainPerSecond = 0.0F;
        this.breath = null;
    }

    /** Changes the player into an animal form and back. */
    RacialAbility(String name, int cooldownSeconds, BeastForms.Form form) {
        super(name, cooldownSeconds);
        this.action = (player, power) -> BeastForms.toggle(player, form);
        this.form = form;
        this.drainPerSecond = form.drainPerSecond();
        this.breath = null;
    }

    /** Goes on while the player holds the key. The cooldown only starts afterwards. */
    RacialAbility(String name, int cooldownSeconds, float drainPerSecond, Breaths.Breath breath) {
        super(name, cooldownSeconds);
        this.action = (player, power) -> Breaths.start(player, this, power);
        this.form = BeastForms.Form.NONE;
        this.drainPerSecond = drainPerSecond;
        this.breath = breath;
    }

    /** Whether it goes on while the key is held. */
    public boolean isHeld() {
        return this.breath != null;
    }

    /** Stamina this uses up every second while it lasts. */
    public float drainPerSecond() {
        return this.drainPerSecond;
    }

    Breaths.Breath breath() {
        return this.breath;
    }

    @Override
    public boolean coolsDownLater() {
        return this.isHeld();
    }

    /** Whether using this would only change a player in the given form back. */
    public boolean endsForm(BeastForms.Form current) {
        return this.form != BeastForms.Form.NONE && this.form == current;
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        return this.action.run(player, level);
    }

    // --- Tools -----------------------------------------------------------------------------------------------------

    /** Everything around the player that can be hurt: hostile ones first, and of those the closest. Those in caves below do not count, unless the player is in the air. */
    public static List<LivingEntity> enemies(ServerPlayer player, double range) {
        return targetsAround(player, player.getBoundingBox().inflate(range, player.onGround() ? Math.min(range, 4.0) : range, range)).stream()
            .filter(target -> target.distanceTo(player) <= range + target.getBbWidth()).sorted(Comparator.<LivingEntity>comparingInt(target -> isHostile(player, target) ? 0 : 1).thenComparingDouble(player::distanceToSqr)).toList();
    }

    /** One of the targets by chance. Peaceful mobs are only chosen if there is nothing else. */
    public static LivingEntity anyOf(ServerPlayer player, List<LivingEntity> targets) {
        List<LivingEntity> hostile = targets.stream().filter(target -> isHostile(player, target)).toList();
        List<LivingEntity> choice = hostile.isEmpty() ? targets : hostile;
        return choice.get(player.getRandom().nextInt(choice.size()));
    }

    /** Enemies where the player looks. On the ground it does not matter whether they look up or down. */
    public static List<LivingEntity> enemiesInFront(ServerPlayer player, double range, double minDot) {
        Vec3 look = player.getLookAngle();
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        return enemies(player, range).stream().filter(target -> {
            Vec3 toward = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
            return toward.length() < 1.5 && Math.abs(target.getY() - player.getY()) < 3.0 || player.onGround() && toward.normalize().dot(facing) > minDot
                || target.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize().dot(look) > minDot;
        }).toList();
    }

    public static List<LivingEntity> enemiesAt(ServerPlayer player, Vec3 center, double range) {
        return targetsAround(player, AABB.ofSize(center, range * 2.0, range * 2.0, range * 2.0));
    }

    /** The enemy the player looks at, or the closest to where they look. */
    public static @Nullable LivingEntity aimedAt(ServerPlayer player, double range) {
        Vec3 look = player.getLookAngle();
        return enemies(player, range).stream().filter(player::hasLineOfSight)
            .filter(target -> target.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize().dot(look) > 0.8)
            .max(Comparator.comparingDouble(target -> target.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize().dot(look))).orElse(null);
    }

    /** Allies: the player, team mates, and everyone who could not be hurt by them. */
    public static List<Player> friends(ServerPlayer player, double range) {
        return player.level().getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(range),
            other -> other.isAlive() && !other.isSpectator() && (other == player || other.isAlliedTo(player) || !player.canHarmPlayer(other)));
    }

    /** Where the player looks, up to a wall. */
    public static Vec3 lookTarget(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        return player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
    }

    public static boolean strike(ServerPlayer player, LivingEntity target, float damage) {
        return target.hurtServer(player.level(), player.damageSources().playerAttack(player), damage);
    }

    public static boolean magic(ServerPlayer player, LivingEntity target, float damage) {
        return target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), damage);
    }

    public static void effect(ServerPlayer player, LivingEntity target, Holder<MobEffect> effect, int ticks, int strength) {
        target.addEffect(new MobEffectInstance(effect, ticks, strength), player);
    }

    /** Throws a target away from a point, or toward it if the strength is negative. Heavy ones move less. */
    public static void push(LivingEntity target, Vec3 from, double strength, double up) {
        double share = 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        Vec3 away = target.position().subtract(from).multiply(1.0, 0.0, 1.0);
        away = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize();
        target.push(away.x * strength * share, up * share, away.z * strength * share);
        target.hurtMarked = true;
    }

    public static void leap(ServerPlayer player, Vec3 motion) {
        player.setDeltaMovement(motion);
        player.hurtMarked = true;
        player.resetFallDistance();
    }

    public static void burst(ServerPlayer player, ParticleOptions particle, double range, int count) {
        player.level().sendParticles(particle, player.getX(), player.getY(0.5), player.getZ(), count, range / 2.2, 0.7, range / 2.2, 0.04);
    }

    public static void at(ServerPlayer player, ParticleOptions particle, Vec3 spot, int count, double spread) {
        player.level().sendParticles(particle, spot.x, spot.y, spot.z, count, spread, spread, spread, 0.03);
    }

    public static void ring(ServerPlayer player, ParticleOptions particle, Vec3 center, double radius) {
        int points = (int) (radius * 9.0);
        for (int point = 0; point < points; point++) {
            double angle = Math.PI * 2.0 * point / points;
            player.level().sendParticles(particle, center.x + Math.cos(angle) * radius, center.y + 0.2, center.z + Math.sin(angle) * radius, 1, 0.0, 0.03, 0.0, 0.0);
        }
    }

    public static void line(ServerPlayer player, ParticleOptions particle, Vec3 from, Vec3 to) {
        double length = from.distanceTo(to);
        for (double along = 0.0; along < length; along += 0.4) {
            Vec3 point = from.lerp(to, along / length);
            player.level().sendParticles(particle, point.x, point.y, point.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
    }

    public static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.2F, pitch);
    }

    public static void sound(ServerPlayer player, Holder<SoundEvent> sound, float pitch) {
        sound(player, sound.value(), pitch);
    }

    /** Low ceilings and steps are no reason to stay. All of this is too little to end up behind a floor. */
    private static final double[] HEIGHTS = {0.0, 0.5, 1.0, -0.5, -1.0, -1.2};

    /** Moves the player as far as there is room, at most to the given spot. */
    public static boolean blink(ServerPlayer player, Vec3 goal) {
        Vec3 path = goal.subtract(player.position());
        for (double share = 1.0; share > 0.15; share -= 0.08) {
            Vec3 spot = player.position().add(path.scale(share));
            for (double up : HEIGHTS) {
                if (player.level().noCollision(player, player.getBoundingBox().move(spot.add(0.0, up, 0.0).subtract(player.position())))) {
                    player.teleportTo(spot.x, spot.y + up, spot.z);
                    player.resetFallDistance();
                    return true;
                }
            }
        }
        return false;
    }
}
