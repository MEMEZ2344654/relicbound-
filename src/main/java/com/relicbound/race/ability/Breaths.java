package com.relicbound.race.ability;

import static com.relicbound.race.ability.RacialAbility.at;
import static com.relicbound.race.ability.RacialAbility.effect;
import static com.relicbound.race.ability.RacialAbility.enemiesAt;
import static com.relicbound.race.ability.RacialAbility.enemiesInFront;
import static com.relicbound.race.ability.RacialAbility.line;
import static com.relicbound.race.ability.RacialAbility.lookTarget;
import static com.relicbound.race.ability.RacialAbility.magic;
import static com.relicbound.race.ability.RacialAbility.sound;

import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.BeastForms;
import com.relicbound.race.Races;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** The breath of dragonborn. It goes on for as long as they hold the key and have stamina left. */
public final class Breaths {
    /** What a breath does every tick. */
    @FunctionalInterface
    interface Breath {
        void run(ServerPlayer player, int power, int ticks);
    }

    private static final double RANGE = 12.0;
    private static final double WIDTH = 0.8;
    private static final double LIGHTNING_RANGE = 18.0;
    private static final double JUMP_RANGE = 6.0;
    private static final int LIGHTNING_TARGETS = 5;
    /** Minecraft lets nothing be hurt more often than this. */
    private static final int DAMAGE_TICKS = 10;
    /** A short tap still gives a real burst. */
    private static final int SHORTEST = 10;

    private static final class Active {
        private final ServerPlayer owner;
        private final RacialAbility ability;
        private final int power;
        private int ticks;
        private boolean released;

        private Active(ServerPlayer owner, RacialAbility ability, int power) {
            this.owner = owner;
            this.ability = ability;
            this.power = power;
        }
    }

    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    private Breaths() {
    }

    static void register(Consumer<RacialAbility> register) {
        register.accept(new RacialAbility("dragon_breath", 1, 16.0F, Breaths::fire));
        register.accept(new RacialAbility("frost_breath", 1, 16.0F, Breaths::frost));
        register.accept(new RacialAbility("arc_breath", 1, 16.0F, Breaths::lightning));
    }

    static boolean start(ServerPlayer player, RacialAbility ability, int power) {
        if (isActive(player)) {
            return false;
        }
        ACTIVE.put(player.getUUID(), new Active(player, ability, power));
        sound(player, SoundEvents.ENDER_DRAGON_GROWL, 1.6F);
        return true;
    }

    public static boolean isActive(ServerPlayer player) {
        Active active = ACTIVE.get(player.getUUID());
        return active != null && active.owner == player;
    }

    /** The player let go of the key. */
    public static void release(ServerPlayer player) {
        Active active = ACTIVE.get(player.getUUID());
        if (active != null) {
            active.released = true;
        }
    }

    public static void unload(ServerPlayer player) {
        ACTIVE.remove(player.getUUID());
    }

    public static void tick(ServerPlayer player) {
        Active active = ACTIVE.get(player.getUUID());
        if (active == null) {
            return;
        }
        ActiveRace race = Races.of(player);
        boolean allowed = active.owner == player && player.isAlive() && !player.isSpectator() && race != null
            && Races.powers(player).has(race.race(), active.ability);
        active.ticks++;
        if (!allowed || active.released && active.ticks > SHORTEST || !BeastForms.drain(player, active.ability.drainPerSecond() * (1.0F - Races.upgrade(player, active.ability).stamina()) / 20.0F)) {
            ACTIVE.remove(player.getUUID());
            AbilityCooldowns.start(player, active.ability);
            return;
        }
        active.ability.breath().run(player, active.power, active.ticks);
    }

    // --- Tools -----------------------------------------------------------------------------------------------------

    private static Vec3 mouth(ServerPlayer player) {
        return player.getEyePosition().subtract(0.0, 0.4, 0.0).add(player.getLookAngle().scale(1.3));
    }

    /** Particles that fly out of the mouth, a little ahead so that they do not block the view, and spread on their way. */
    private static void stream(ServerPlayer player, ParticleOptions particle, int count, double speed, double spread) {
        Vec3 from = mouth(player);
        Vec3 look = player.getLookAngle();
        RandomSource random = player.getRandom();
        for (int index = 0; index < count; index++) {
            Vec3 way = look.add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread);
            Vec3 start = from.add(look.scale(random.nextDouble() * 0.8));
            // With a count of 0, the numbers that follow are a direction.
            player.level().sendParticles(particle, start.x, start.y, start.z, 0, way.x, way.y, way.z, speed * (0.7 + random.nextDouble() * 0.6));
        }
    }

    private static boolean isTimeToHurt(int ticks) {
        return ticks % DAMAGE_TICKS == 3;
    }

    private static List<LivingEntity> inBreath(ServerPlayer player) {
        return enemiesInFront(player, RANGE, WIDTH).stream().filter(player::hasLineOfSight).toList();
    }

    // --- The three breaths -----------------------------------------------------------------------------------------

    private static void fire(ServerPlayer player, int power, int ticks) {
        stream(player, ParticleTypes.FLAME, 7, 0.75, 0.09);
        stream(player, ModParticles.of(PrimordialElement.FIRE), 5, 1.3, 0.1);
        if (ticks % 3 == 0) {
            stream(player, ParticleTypes.SMALL_FLAME, 4, 0.9, 0.13);
        }
        if (ticks % 5 == 1) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7F, 0.6F + player.getRandom().nextFloat() * 0.2F);
        }
        if (isTimeToHurt(ticks)) {
            for (LivingEntity target : inBreath(player)) {
                magic(player, target, 6.0F + 1.1F * power);
                target.igniteForSeconds(6.0F);
            }
        }
    }

    /** Cold builds up until the target is frozen through. From then on it cannot move, and slowly dies. */
    private static void frost(ServerPlayer player, int power, int ticks) {
        stream(player, ParticleTypes.SNOWFLAKE, 10, 0.7, 0.09);
        stream(player, ParticleTypes.ITEM_SNOWBALL, 2, 0.6, 0.1);
        if (ticks % 3 == 0) {
            stream(player, ParticleTypes.CLOUD, 1, 0.9, 0.08);
        }
        if (ticks % 6 == 1) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 0.6F, 0.6F + player.getRandom().nextFloat() * 0.2F);
        }
        if (isTimeToHurt(ticks)) {
            for (LivingEntity target : inBreath(player)) {
                target.clearFire();
                effect(player, target, MobEffects.SLOWNESS, 60, 2);
                magic(player, target, 4.0F + 0.8F * power);
                FrozenFoes.chill(player, target, power);
            }
        }
    }

    /** Jumps from the closest enemy in the way to others near it, or into whatever the player looks at. */
    private static void lightning(ServerPlayer player, int power, int ticks) {
        boolean hurts = isTimeToHurt(ticks);
        if (ticks % 2 == 0 || hurts) {
            Vec3 from = mouth(player);
            Vec3 look = player.getLookAngle();
            LivingEntity next = enemiesInFront(player, LIGHTNING_RANGE, WIDTH).stream().filter(player::hasLineOfSight)
                .max(Comparator.comparingDouble(target -> target.getBoundingBox().getCenter().subtract(from).normalize().dot(look))).orElse(null);
            if (next == null) {
                bolt(player, from, lookTarget(player, LIGHTNING_RANGE * 0.7));
            }
            List<LivingEntity> hit = new ArrayList<>();
            float damage = 6.0F + 1.1F * power;
            Vec3 start = from;
            while (next != null && hit.size() < LIGHTNING_TARGETS) {
                Vec3 to = next.getBoundingBox().getCenter();
                bolt(player, start, to);
                if (hurts) {
                    at(player, ParticleTypes.ELECTRIC_SPARK, to, 8, 0.3);
                    magic(player, next, damage);
                    effect(player, next, MobEffects.SLOWNESS, 15, 3);
                    damage *= 0.85F;
                }
                hit.add(next);
                start = to;
                next = enemiesAt(player, to, JUMP_RANGE).stream().filter(target -> !hit.contains(target) && target.hasLineOfSight(hit.getLast()))
                    .min(Comparator.comparingDouble(target -> target.distanceToSqr(to))).orElse(null);
            }
        }
        if (ticks % 7 == 1) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.45F, 1.5F + player.getRandom().nextFloat() * 0.4F);
        }
    }

    /** A crooked line. */
    private static void bolt(ServerPlayer player, Vec3 from, Vec3 to) {
        RandomSource random = player.getRandom();
        int parts = Math.max(2, (int) (from.distanceTo(to) / 1.8));
        Vec3 last = from;
        for (int part = 1; part <= parts; part++) {
            Vec3 next = from.lerp(to, (double) part / parts);
            if (part < parts) {
                next = next.add(random.nextGaussian() * 0.25, random.nextGaussian() * 0.25, random.nextGaussian() * 0.25);
            }
            line(player, part % 2 == 0 ? ParticleTypes.ELECTRIC_SPARK : ModParticles.of(PrimordialElement.LIGHTNING), last, next);
            last = next;
        }
    }
}
