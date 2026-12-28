package com.relicbound.race.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The building blocks for the powers in the trees of the races and for mastered weapons. A power is a list of {@link Move}s, such as a wave or a
 * meteor, and every move that attacks has a list of {@link Hit}s, which say what happens to whoever it reaches.
 */
public final class Moves {
    /** What happens to a target. */
    @FunctionalInterface
    public interface Hit {
        void on(ServerPlayer player, LivingEntity target, int power);
    }

    /**
     * One use of a power.
     *
     * @param name   what goes on for a while is saved under this name, so that using the power again replaces it
     * @param target whoever was just hit by a weapon, if that was the reason for this
     */
    public record Cast(ServerPlayer player, int power, String name, @Nullable LivingEntity target) {
        /** Runs something every few ticks, as long as the player stays in the same dimension. */
        private void last(double seconds, int interval, Consumer<ServerPlayer> action) {
            ServerLevel level = this.player.level();
            LastingEffects.start(this.player, this.name, (int) Math.round(seconds * 20.0), interval, owner -> {
                if (owner.level() == level) {
                    action.accept(owner);
                }
            });
        }

        private void hit(LivingEntity target, Hit... hits) {
            for (Hit hit : hits) {
                hit.on(this.player, target, this.power);
            }
        }
    }

    /** Returns false if there was nothing to do. What comes after it is then left out, and the power can be used again right away. */
    @FunctionalInterface
    public interface Move {
        boolean run(Cast cast);
    }

    /** Minecraft lets nothing be hurt more often than this. */
    private static final int HURT_TICKS = 10;
    private static final int METEOR_TICKS = 16;
    private static final int LONGEST_LEAP = 80;

    private Moves() {
    }

    /** Makes an ability out of moves, which happen one after the other. */
    static RacialAbility power(String name, int cooldownSeconds, Move... moves) {
        return new RacialAbility(name, cooldownSeconds, (player, power) -> perform(player, power, name, null, moves));
    }

    /** Runs moves one after the other. Returns false if the first one found nothing to do. */
    public static boolean perform(ServerPlayer player, int power, String name, @Nullable LivingEntity target, Move... moves) {
        for (int index = 0; index < moves.length; index++) {
            if (!moves[index].run(new Cast(player, power, name + "/" + index, target))) {
                return index > 0;
            }
        }
        return true;
    }

    // --- Hits ------------------------------------------------------------------------------------------------------

    /** Magic damage. */
    public static Hit hurt(double damage, double perPower) {
        return (player, target, power) -> RacialAbility.magic(player, target, (float) (damage + perPower * power));
    }

    /** Damage like that of a weapon. */
    public static Hit cut(double damage, double perPower) {
        return (player, target, power) -> RacialAbility.strike(player, target, (float) (damage + perPower * power));
    }

    /** Hurts more the weaker the target is already: up to two and a half times as much. */
    public static Hit finish(double damage, double perPower) {
        return (player, target, power) -> RacialAbility.magic(player, target, (float) ((damage + perPower * power) * (1.0 + 1.5 * (1.0 - target.getHealth() / target.getMaxHealth()))));
    }

    public static Hit burn(double seconds) {
        return (player, target, power) -> target.igniteForSeconds((float) seconds);
    }

    public static Hit freeze() {
        return (player, target, power) -> {
            target.clearFire();
            RacialAbility.effect(player, target, MobEffects.SLOWNESS, 60, 2);
            FrozenFoes.chill(player, target, power);
        };
    }

    public static Hit curse(Holder<MobEffect> effect, double seconds, int strength) {
        return (player, target, power) -> RacialAbility.effect(player, target, effect, (int) (seconds * 20.0), strength);
    }

    /** Away from the player. */
    public static Hit knock(double strength, double up) {
        return (player, target, power) -> RacialAbility.push(target, player.position(), strength, up);
    }

    /** Toward the player, harder from far away. */
    public static Hit pull(double strength) {
        return (player, target, power) -> RacialAbility.push(target, player.position(), -Math.min(1.5, target.distanceTo(player) * 0.18 * strength), 0.2);
    }

    /** Heals the player for every target. */
    public static Hit drain(double health, double perPower) {
        return (player, target, power) -> player.heal((float) (health + perPower * power));
    }

    /** Lets a target forget whom it was after. */
    public static Hit confuse() {
        return (player, target, power) -> {
            if (target instanceof Mob mob) {
                mob.setTarget(null);
            }
        };
    }

    // --- Attacks ---------------------------------------------------------------------------------------------------

    /** Whoever was just hit. */
    public static Move struck(ParticleOptions particle, Hit... hits) {
        return cast -> {
            if (cast.target != null) {
                RacialAbility.at(cast.player, particle, cast.target.getBoundingBox().getCenter(), 25, 0.35);
                cast.hit(cast.target, hits);
            }
            return true;
        };
    }

    /** Everything around whoever was just hit, and them too. */
    public static Move blast(double radius, ParticleOptions particle, Hit... hits) {
        return cast -> {
            Vec3 center = cast.target == null ? cast.player.position() : cast.target.position();
            RacialAbility.enemiesAt(cast.player, center.add(0.0, 0.5, 0.0), radius).forEach(target -> cast.hit(target, hits));
            RacialAbility.ring(cast.player, particle, center, radius);
            RacialAbility.at(cast.player, particle, center.add(0.0, 0.8, 0.0), (int) (radius * 18.0), radius / 2.6);
            return true;
        };
    }

    /** Everything around the player, at once. */
    public static Move nova(double range, ParticleOptions particle, Hit... hits) {
        return cast -> {
            RacialAbility.enemies(cast.player, range).forEach(target -> cast.hit(target, hits));
            for (double radius = 1.5; radius <= range; radius += 2.0) {
                RacialAbility.ring(cast.player, particle, cast.player.position(), radius);
            }
            RacialAbility.burst(cast.player, particle, range, (int) (range * 8.0));
            return true;
        };
    }

    /** Everything in front of the player. */
    public static Move cone(double range, double width, ParticleOptions particle, Hit... hits) {
        return cast -> {
            ServerPlayer player = cast.player;
            RacialAbility.enemiesInFront(player, range, 1.0 - width).stream().filter(player::hasLineOfSight).forEach(target -> cast.hit(target, hits));
            RandomSource random = player.getRandom();
            Vec3 from = player.getEyePosition().subtract(0.0, 0.4, 0.0);
            Vec3 look = player.getLookAngle();
            for (int index = 0; index < range * 14.0; index++) {
                double far = 1.0 + random.nextDouble() * (range - 1.0);
                Vec3 way = look.add(random.nextGaussian() * width * 0.45, random.nextGaussian() * width * 0.2, random.nextGaussian() * width * 0.45).normalize();
                RacialAbility.at(player, particle, from.add(way.scale(far)), 1, 0.05);
            }
            return true;
        };
    }

    /** Everything on a straight line, up to a wall. */
    public static Move beam(double range, ParticleOptions particle, Hit... hits) {
        return cast -> {
            Vec3 from = cast.player.getEyePosition().subtract(0.0, 0.3, 0.0);
            Vec3 to = RacialAbility.lookTarget(cast.player, range);
            along(cast, from, to, hits);
            RacialAbility.line(cast.player, particle, from.add(cast.player.getLookAngle()), to);
            RacialAbility.at(cast.player, particle, to, 25, 0.4);
            return true;
        };
    }

    private static void along(Cast cast, Vec3 from, Vec3 to, Hit... hits) {
        for (LivingEntity target : RacialAbility.enemiesAt(cast.player, from.lerp(to, 0.5), from.distanceTo(to) / 2.0 + 2.0)) {
            AABB reach = target.getBoundingBox().inflate(0.9);
            if (reach.contains(from) || reach.contains(to) || reach.clip(from, to).isPresent()) {
                cast.hit(target, hits);
            }
        }
    }

    /** One target, the one the player looks at. */
    public static Move bolt(double range, ParticleOptions particle, Hit... hits) {
        return cast -> {
            LivingEntity target = RacialAbility.aimedAt(cast.player, range);
            if (target == null) {
                return false;
            }
            Vec3 middle = target.getBoundingBox().getCenter();
            RacialAbility.line(cast.player, particle, cast.player.getEyePosition().subtract(0.0, 0.4, 0.0), middle);
            RacialAbility.at(cast.player, particle, middle, 30, 0.4);
            cast.hit(target, hits);
            return true;
        };
    }

    /** Jumps from the target the player looks at to others near it. */
    public static Move chain(double range, int targets, ParticleOptions particle, Hit... hits) {
        return cast -> {
            LivingEntity next = RacialAbility.aimedAt(cast.player, range);
            if (next == null) {
                return false;
            }
            List<LivingEntity> done = new ArrayList<>();
            Vec3 from = cast.player.getEyePosition().subtract(0.0, 0.4, 0.0);
            while (next != null && done.size() < targets) {
                Vec3 middle = next.getBoundingBox().getCenter();
                RacialAbility.line(cast.player, particle, from, middle);
                RacialAbility.at(cast.player, particle, middle, 12, 0.3);
                done.add(next);
                cast.hit(next, hits);
                from = middle;
                next = RacialAbility.enemiesAt(cast.player, middle, 7.0).stream().filter(target -> !done.contains(target))
                    .min(Comparator.comparingDouble(target -> target.distanceToSqr(middle))).orElse(null);
            }
            return true;
        };
    }

    /** Spreads out from the player and reaches everyone once. */
    public static Move wave(double range, ParticleOptions particle, Hit... hits) {
        return cast -> {
            Vec3 center = cast.player.position();
            Set<LivingEntity> reached = new HashSet<>();
            double[] radius = {0.0};
            cast.last(range / 10.0 + 0.2, 2, owner -> {
                radius[0] = Math.min(range, radius[0] + 1.0);
                RacialAbility.ring(owner, particle, center, radius[0]);
                RacialAbility.enemiesAt(owner, center, radius[0]).stream().filter(target -> target.position().distanceTo(center) <= radius[0] + 1.0 && reached.add(target))
                    .forEach(target -> cast.hit(target, hits));
            });
            return true;
        };
    }

    /** Comes down where the player looks, again and again. */
    public static Move rain(double range, double radius, double seconds, ParticleOptions particle, Hit... hits) {
        return cast -> {
            Vec3 center = RacialAbility.lookTarget(cast.player, range);
            RacialAbility.ring(cast.player, particle, center, radius);
            cast.last(seconds, HURT_TICKS / 2, owner -> {
                RandomSource random = owner.getRandom();
                for (int drop = 0; drop < radius * 1.5; drop++) {
                    double angle = random.nextDouble() * Math.PI * 2.0;
                    double away = Math.sqrt(random.nextDouble()) * radius;
                    Vec3 ground = center.add(Math.cos(angle) * away, 0.1, Math.sin(angle) * away);
                    owner.level().sendParticles(particle, ground.x, ground.y + 3.0, ground.z, 7, 0.05, 1.6, 0.05, 0.0);
                    RacialAbility.at(owner, particle, ground, 4, 0.2);
                }
                if (owner.tickCount % HURT_TICKS < HURT_TICKS / 2) {
                    RacialAbility.enemiesAt(owner, center, radius).forEach(target -> cast.hit(target, hits));
                }
            });
            return true;
        };
    }

    /** A circle on the ground that stays where the player stands or, with a range, where they look. */
    public static Move field(double range, double radius, double seconds, ParticleOptions particle, Hit... hits) {
        return cast -> {
            Vec3 center = range <= 0.0 ? cast.player.position() : RacialAbility.lookTarget(cast.player, range);
            RacialAbility.ring(cast.player, particle, center, radius);
            cast.last(seconds, HURT_TICKS, owner -> {
                RacialAbility.ring(owner, particle, center, radius);
                owner.level().sendParticles(particle, center.x, center.y + 0.3, center.z, (int) (radius * 5.0), radius / 2.2, 0.25, radius / 2.2, 0.01);
                RacialAbility.enemiesAt(owner, center, radius).forEach(target -> cast.hit(target, hits));
            });
            return true;
        };
    }

    /** Goes along with the player. */
    public static Move aura(double radius, double seconds, ParticleOptions particle, Hit... hits) {
        return cast -> {
            RacialAbility.ring(cast.player, particle, cast.player.position(), radius);
            int[] run = {0};
            cast.last(seconds, 2, owner -> {
                // Four lights that circle the player.
                for (int light = 0; light < 4; light++) {
                    double angle = run[0] * 0.35 + Math.PI / 2.0 * light;
                    owner.level().sendParticles(particle, owner.getX() + Math.cos(angle) * radius * 0.8, owner.getY() + 0.9, owner.getZ() + Math.sin(angle) * radius * 0.8, 2, 0.08, 0.12, 0.08, 0.0);
                }
                if (++run[0] % (HURT_TICKS / 2) == 0) {
                    RacialAbility.enemies(owner, radius).forEach(target -> cast.hit(target, hits));
                }
            });
            return true;
        };
    }

    /** Falls out of the sky, onto what the player looks at. */
    public static Move meteor(double range, double radius, ParticleOptions particle, Hit... hits) {
        return cast -> {
            LivingEntity aimed = RacialAbility.aimedAt(cast.player, range);
            Vec3 center = aimed != null ? aimed.position() : RacialAbility.lookTarget(cast.player, range);
            RacialAbility.ring(cast.player, particle, center, radius);
            int[] run = {0};
            cast.last(METEOR_TICKS / 20.0, 2, owner -> {
                double left = 1.0 - (++run[0] * 2.0) / METEOR_TICKS;
                if (left > 0.0) {
                    RacialAbility.at(owner, particle, center.add(left * 5.0, left * 16.0, left * 2.0), (int) (14 + radius * 4.0), 0.2 + radius * 0.1);
                    return;
                }
                RacialAbility.enemiesAt(owner, center, radius).forEach(target -> cast.hit(target, hits));
                RacialAbility.at(owner, particle, center.add(0.0, 0.5, 0.0), (int) (radius * 28.0), radius / 2.5);
                RacialAbility.at(owner, ParticleTypes.EXPLOSION, center.add(0.0, 0.8, 0.0), (int) radius * 2, radius / 3.0);
                owner.level().playSound(null, BlockPos.containing(center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.6F, 0.7F);
            });
            return true;
        };
    }

    /** A jump that ends with a blow. */
    public static Move slam(double up, double forward, double radius, ParticleOptions particle, Hit... hits) {
        return cast -> {
            Vec3 facing = Vec3.directionFromRotation(0.0F, cast.player.getYRot());
            RacialAbility.leap(cast.player, new Vec3(facing.x * forward, up, facing.z * forward));
            int start = cast.player.tickCount;
            cast.last(LONGEST_LEAP / 20.0, 1, owner -> {
                owner.resetFallDistance();
                RacialAbility.at(owner, particle, owner.position().add(0.0, 0.4, 0.0), 2, 0.2);
                if (owner.tickCount - start > 5 && (owner.onGround() || owner.isInWater())) {
                    LastingEffects.stop(owner, cast.name);
                    RacialAbility.enemies(owner, radius).forEach(target -> cast.hit(target, hits));
                    RacialAbility.burst(owner, particle, radius, (int) (radius * 22.0));
                    RacialAbility.ring(owner, particle, owner.position(), radius);
                    RacialAbility.sound(owner, SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.7F);
                }
            });
            return true;
        };
    }

    /** Goes where the player looks, right through everyone on the way. */
    public static Move dash(double distance, ParticleOptions particle, Hit... hits) {
        return cast -> {
            Vec3 up = new Vec3(0.0, 0.9, 0.0);
            Vec3 start = cast.player.position();
            if (!RacialAbility.blink(cast.player, RacialAbility.lookTarget(cast.player, distance).subtract(0.0, 0.5, 0.0))) {
                return false;
            }
            Vec3 end = cast.player.position();
            along(cast, start.add(up), end.add(up), hits);
            RacialAbility.line(cast.player, particle, start.add(up), end.add(up));
            RacialAbility.burst(cast.player, particle, 1.5, 25);
            return true;
        };
    }

    /** Helpers without a body, which go for one enemy after the other. */
    public static Move hunters(double range, double seconds, ParticleOptions particle, Hit... hits) {
        return cast -> {
            int[] run = {0};
            cast.last(seconds, 4, owner -> {
                double angle = ++run[0] * 0.8;
                Vec3 place = owner.position().add(Math.cos(angle) * 1.4, 1.5, Math.sin(angle) * 1.4);
                RacialAbility.at(owner, particle, place, 5, 0.12);
                List<LivingEntity> targets = RacialAbility.enemies(owner, range);
                if (!targets.isEmpty()) {
                    LivingEntity target = RacialAbility.anyOf(owner, targets);
                    Vec3 middle = target.getBoundingBox().getCenter();
                    RacialAbility.line(owner, particle, place, middle);
                    RacialAbility.at(owner, particle, middle, 8, 0.25);
                    cast.hit(target, hits);
                }
            });
            return true;
        };
    }

    // --- Moves for the player and their friends --------------------------------------------------------------------

    public static Move self(Holder<MobEffect> effect, double seconds, int strength) {
        return cast -> {
            RacialAbility.effect(cast.player, cast.player, effect, (int) (seconds * 20.0) + 10 * cast.power, strength);
            return true;
        };
    }

    /** The player too. */
    public static Move allies(double range, Holder<MobEffect> effect, double seconds, int strength) {
        return cast -> {
            RacialAbility.friends(cast.player, range).forEach(friend -> RacialAbility.effect(cast.player, friend, effect, (int) (seconds * 20.0) + 10 * cast.power, strength));
            return true;
        };
    }

    /** Heals the player and their friends. */
    public static Move mend(double range, ParticleOptions particle, double health, double perPower) {
        return cast -> {
            for (Player friend : RacialAbility.friends(cast.player, range)) {
                friend.heal((float) (health + perPower * cast.power));
                RacialAbility.at(cast.player, particle, friend.position().add(0.0, 1.0, 0.0), 16, 0.5);
            }
            return true;
        };
    }

    /** Heals everyone on the player's side who stays in a circle. */
    public static Move spring(double radius, double seconds, ParticleOptions particle, double health, double perPower) {
        return cast -> {
            Vec3 center = cast.player.position();
            cast.last(seconds, 20, owner -> {
                RacialAbility.ring(owner, particle, center, radius);
                owner.level().getEntitiesOfClass(Player.class, AABB.ofSize(center, radius * 2.0, 8.0, radius * 2.0)).stream()
                    .filter(friend -> friend == owner || friend.isAlliedTo(owner) || !owner.canHarmPlayer(friend)).forEach(friend -> friend.heal((float) (health + perPower * cast.power)));
            });
            return true;
        };
    }

    /** Takes away everything bad. */
    public static Move cleanse() {
        return cast -> {
            cast.player.clearFire();
            cast.player.getActiveEffects().stream().map(MobEffectInstance::getEffect).filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL).toList()
                .forEach(cast.player::removeEffect);
            return true;
        };
    }

    /** Everyone who was after the player loses track of them. */
    public static Move vanish(double seconds) {
        return cast -> {
            RacialAbility.effect(cast.player, cast.player, MobEffects.INVISIBILITY, (int) (seconds * 20.0) + 5 * cast.power, 0);
            cast.player.level().getEntitiesOfClass(Mob.class, cast.player.getBoundingBox().inflate(24.0), mob -> mob.getTarget() == cast.player).forEach(mob -> mob.setTarget(null));
            return true;
        };
    }

    /** The next blow that would kill the player does not. */
    public static Move undying(double seconds) {
        return cast -> {
            UndyingGuard.start(cast.player, (int) (seconds * 20.0) + 10 * cast.power);
            return true;
        };
    }

    // --- Looks -----------------------------------------------------------------------------------------------------

    public static Move show(ParticleOptions particle, double range, int count) {
        return cast -> {
            RacialAbility.burst(cast.player, particle, range, count);
            return true;
        };
    }

    public static Move noise(SoundEvent sound, double pitch) {
        return cast -> {
            RacialAbility.sound(cast.player, sound, (float) pitch);
            return true;
        };
    }

    public static Move noise(Holder<SoundEvent> sound, double pitch) {
        return noise(sound.value(), pitch);
    }

    public static ParticleOptions dust(int color) {
        return new DustParticleOptions(color, 1.4F);
    }

    public static ParticleOptions pieces(Block block) {
        return new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState());
    }
}
