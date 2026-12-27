package com.relicbound.primordial;

import static com.relicbound.race.ability.RacialAbility.aimedAt;
import static com.relicbound.race.ability.RacialAbility.at;
import static com.relicbound.race.ability.RacialAbility.blink;
import static com.relicbound.race.ability.RacialAbility.burst;
import static com.relicbound.race.ability.RacialAbility.effect;
import static com.relicbound.race.ability.RacialAbility.enemies;
import static com.relicbound.race.ability.RacialAbility.enemiesAt;
import static com.relicbound.race.ability.RacialAbility.enemiesInFront;
import static com.relicbound.race.ability.RacialAbility.friends;
import static com.relicbound.race.ability.RacialAbility.leap;
import static com.relicbound.race.ability.RacialAbility.line;
import static com.relicbound.race.ability.RacialAbility.lookTarget;
import static com.relicbound.race.ability.RacialAbility.push;
import static com.relicbound.race.ability.RacialAbility.ring;

import com.relicbound.Relicbound;
import com.relicbound.config.ServerConfig;
import com.relicbound.particle.ModParticles;
import com.relicbound.progression.Progression;
import com.relicbound.progression.ProgressionEvents;
import com.relicbound.race.ability.LastingEffects;
import com.relicbound.sound.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The powers of the primordial items: three for each element, and a special attack that every fourth full strike sets free.
 * None of them ever changes a block.
 */
public final class PrimordialPowers {
    public static final ResourceKey<DamageType> DAMAGE =
        ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "primordial"));
    /** While this runs, the next strike comes out of nowhere. */
    static final String UNSEEN = "primordial_unseen";

    private static final float DRAGON_FIRE_HEALING = 0.12F;
    private static final int DRAGON_FROST_TICKS = 80;
    private static final float EXECUTE_BELOW = 0.2F;

    private static final Map<PrimordialElement, List<PrimordialAbility>> POWERS = new EnumMap<>(PrimordialElement.class);

    static {
        put(PrimordialElement.EARTH, "mountain_fangs", 9, PrimordialPowers::mountainFangs, "mountains_embrace", 28, PrimordialPowers::mountainsEmbrace,
            "worldbreaker", 90, PrimordialPowers::worldbreaker);
        put(PrimordialElement.FIRE, "eruption", 9, PrimordialPowers::eruption, "phoenix_rush", 14, PrimordialPowers::phoenixRush,
            "falling_star", 90, PrimordialPowers::fallingStar);
        put(PrimordialElement.WATER, "tidal_wave", 10, PrimordialPowers::tidalWave, "wellspring", 30, PrimordialPowers::wellspring,
            "maelstrom", 90, PrimordialPowers::maelstrom);
        put(PrimordialElement.WIND, "sky_blades", 7, PrimordialPowers::skyBlades, "skyward", 16, PrimordialPowers::skyward,
            "heart_of_the_storm", 90, PrimordialPowers::heartOfTheStorm);
        put(PrimordialElement.LIGHTNING, "chain_lightning", 8, PrimordialPowers::chainLightning, "bolt_step", 10, PrimordialPowers::boltStep,
            "heavens_verdict", 90, PrimordialPowers::heavensVerdict);
        put(PrimordialElement.DARK, "grasping_dark", 11, PrimordialPowers::graspingDark, "walk_unseen", 22, PrimordialPowers::walkUnseen,
            "devouring_night", 95, PrimordialPowers::devouringNight);
        put(PrimordialElement.LIGHT, "lance_of_dawn", 9, PrimordialPowers::lanceOfDawn, "aegis_of_morning", 30, PrimordialPowers::aegisOfMorning,
            "last_dawn", 95, PrimordialPowers::lastDawn);
    }

    private PrimordialPowers() {
    }

    private static void put(PrimordialElement element, String first, int firstCooldown, PrimordialAbility.Action firstAction, String second, int secondCooldown,
                            PrimordialAbility.Action secondAction, String third, int thirdCooldown, PrimordialAbility.Action thirdAction) {
        POWERS.put(element, List.of(new PrimordialAbility(element, first, firstCooldown, firstAction), new PrimordialAbility(element, second, secondCooldown, secondAction),
            new PrimordialAbility(element, third, thirdCooldown, thirdAction)));
    }

    /** The three powers of an element, the greatest last. */
    public static List<PrimordialAbility> of(PrimordialElement element) {
        return POWERS.get(element);
    }

    // --- Tools -----------------------------------------------------------------------------------------------------

    /** Damage by an element itself. Armor does not help against it, but some protection from magic does. */
    public static DamageSource source(ServerLevel level, @Nullable Entity attacker) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DAMAGE), attacker);
    }

    /** Hurts a target with an element. Everything that makes an element stronger or weaker is counted here. */
    static boolean blast(ServerPlayer player, PrimordialElement element, LivingEntity target, float damage) {
        float amount = damage * Primordials.strength(player, element) * element.against(Primordials.elementOf(target));
        if (target instanceof Player) {
            amount *= ServerConfig.PRIMORDIAL_PVP.get().floatValue();
        }
        // Powers strike many times in a row, and each one counts.
        target.invulnerableTime = 0;
        boolean hurt = target.hurtServer(player.level(), source(player.level(), player), amount);
        if (hurt && Primordials.resonates(player, element)) {
            // The blood of dragons answers in its own way.
            if (element == PrimordialElement.FIRE) {
                player.heal(Math.min(4.0F, amount * DRAGON_FIRE_HEALING));
            } else if (element == PrimordialElement.WATER) {
                effect(player, target, MobEffects.SLOWNESS, DRAGON_FROST_TICKS, 2);
                if (target.canFreeze()) {
                    target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + DRAGON_FROST_TICKS));
                }
            } else {
                effect(player, player, MobEffects.SPEED, 60, 1);
            }
        }
        return hurt;
    }

    static void heal(ServerPlayer player, PrimordialElement element, LivingEntity target, float amount) {
        target.heal(amount * Primordials.strength(player, element));
    }

    private static boolean isBoss(LivingEntity target) {
        return target.getType().is(ProgressionEvents.BOSSES);
    }

    /** Moves a target toward a point. Bosses stand firm. */
    private static void pull(LivingEntity target, Vec3 center, double strength, double up) {
        if (isBoss(target)) {
            return;
        }
        Vec3 way = center.subtract(target.position());
        double distance = way.length();
        if (distance > 0.6) {
            Vec3 motion = way.scale(Math.min(strength, distance * 0.3) / distance);
            target.setDeltaMovement(target.getDeltaMovement().scale(0.5).add(motion.x, motion.y * 0.4 + up, motion.z));
            target.hurtMarked = true;
        }
        target.resetFallDistance();
    }

    private static ParticleOptions mote(PrimordialElement element) {
        return ModParticles.of(element);
    }

    private static ParticleOptions pieces(Block block) {
        return new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState());
    }

    private static void cast(ServerPlayer player, PrimordialElement element, float pitch) {
        play(player, player.position(), ModSounds.primordialCast(element), 1.3F, pitch);
    }

    private static void surge(ServerPlayer player, PrimordialElement element) {
        play(player, player.position(), ModSounds.primordialSurge(element), 2.5F, 1.0F);
    }

    private static void play(ServerPlayer player, Vec3 spot, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, spot.x, spot.y, spot.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static Vec3 facing(ServerPlayer player) {
        return Vec3.directionFromRotation(0.0F, player.getYRot());
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /** The ground near a spot, a few blocks up or down at most. */
    private static Vec3 ground(ServerPlayer player, Vec3 spot, int reach) {
        ServerLevel level = player.level();
        BlockPos.MutableBlockPos pos = BlockPos.containing(spot).mutable();
        for (int up = 0; up < 3 && !isFree(level, pos); up++) {
            pos.move(0, 1, 0);
        }
        for (int down = 0; down < reach; down++) {
            pos.move(0, -1, 0);
            if (!isFree(level, pos)) {
                return new Vec3(spot.x, pos.getY() + 1.0, spot.z);
            }
        }
        return spot;
    }

    private static void column(ServerPlayer player, ParticleOptions particle, Vec3 base, double height, int count, double width) {
        player.level().sendParticles(particle, base.x, base.y + height / 2.0, base.z, count, width, height / 3.0, width, 0.02);
    }

    // --- Earth -----------------------------------------------------------------------------------------------------

    private static boolean mountainFangs(ServerPlayer player, int power) {
        Vec3 start = player.position();
        Vec3 way = facing(player);
        Set<LivingEntity> hit = new HashSet<>();
        int[] step = {0};
        cast(player, PrimordialElement.EARTH, 1.0F);
        LastingEffects.start(player, "primordial_fangs", 14, 1, owner -> {
            Vec3 spot = ground(owner, start.add(way.scale(1.5 + step[0]++)), 5);
            column(owner, pieces(Blocks.DEEPSLATE), spot, 2.4, 22, 0.3);
            column(owner, mote(PrimordialElement.EARTH), spot, 2.8, 6, 0.3);
            if (step[0] % 3 == 0) {
                play(owner, spot, SoundEvents.DEEPSLATE_BREAK, 1.0F, 0.6F);
            }
            for (LivingEntity target : enemiesAt(owner, spot.add(0.0, 1.0, 0.0), 1.8)) {
                if (hit.add(target)) {
                    blast(owner, PrimordialElement.EARTH, target, 22.0F + 2.5F * power);
                    push(target, start, 0.25, 0.85);
                    effect(owner, target, MobEffects.SLOWNESS, 60, 2);
                }
            }
        });
        return true;
    }

    private static boolean mountainsEmbrace(ServerPlayer player, int power) {
        for (Player friend : friends(player, 9.0)) {
            effect(player, friend, MobEffects.ABSORPTION, 240, friend == player ? 3 + power / 3 : 1);
            effect(player, friend, MobEffects.RESISTANCE, 240, friend == player ? 1 : 0);
        }
        for (LivingEntity target : enemies(player, 5.0)) {
            blast(player, PrimordialElement.EARTH, target, 8.0F + power);
            push(target, player.position(), 1.3, 0.4);
        }
        LastingEffects.start(player, "primordial_embrace", 240, 8, owner -> {
            double angle = owner.tickCount * 0.12;
            for (int stone = 0; stone < 4; stone++) {
                double at = angle + stone * Math.PI / 2.0;
                at(owner, stone % 2 == 0 ? pieces(Blocks.DEEPSLATE) : mote(PrimordialElement.EARTH), owner.position().add(Math.cos(at) * 1.3, 1.0, Math.sin(at) * 1.3), 3, 0.1);
            }
        });
        burst(player, pieces(Blocks.DEEPSLATE), 2.5, 90);
        ring(player, mote(PrimordialElement.EARTH), player.position(), 3.0);
        cast(player, PrimordialElement.EARTH, 0.7F);
        return true;
    }

    private static boolean worldbreaker(ServerPlayer player, int power) {
        Vec3 center = player.position();
        int[] wave = {0};
        surge(player, PrimordialElement.EARTH);
        LastingEffects.start(player, "primordial_worldbreaker", 42, 14, owner -> {
            double radius = new double[] {6.0, 10.0, 15.0}[wave[0]++ % 3];
            for (double inner = 1.5; inner <= radius; inner += 1.5) {
                ring(owner, pieces(Blocks.DEEPSLATE), center, inner);
            }
            ring(owner, mote(PrimordialElement.EARTH), center.add(0.0, 0.4, 0.0), radius);
            ring(owner, ParticleTypes.CAMPFIRE_COSY_SMOKE, center, radius * 0.7);
            play(owner, center, SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.5F);
            for (LivingEntity target : enemiesAt(owner, center, radius)) {
                if (target.position().distanceTo(center) <= radius + 1.0) {
                    blast(owner, PrimordialElement.EARTH, target, 26.0F + 3.0F * power);
                    push(target, center, 0.3, 0.9);
                    effect(owner, target, MobEffects.SLOWNESS, 100, 3);
                    effect(owner, target, MobEffects.WEAKNESS, 100, 0);
                }
            }
        });
        return true;
    }

    // --- Fire ------------------------------------------------------------------------------------------------------

    private static boolean eruption(ServerPlayer player, int power) {
        LivingEntity aimed = aimedAt(player, 24.0);
        Vec3 spot = ground(player, aimed != null ? aimed.position() : lookTarget(player, 24.0), 12);
        int[] pulse = {0};
        cast(player, PrimordialElement.FIRE, 1.0F);
        ring(player, ParticleTypes.FLAME, spot, 3.0);
        LastingEffects.start(player, "primordial_eruption", 70, 10, owner -> {
            boolean first = pulse[0]++ == 0;
            column(owner, ParticleTypes.LAVA, spot, first ? 4.0 : 1.0, first ? 40 : 5, 1.0);
            column(owner, mote(PrimordialElement.FIRE), spot, first ? 7.0 : 1.5, first ? 110 : 14, first ? 0.8 : 1.6);
            if (first) {
                play(owner, spot, SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.8F);
            }
            for (LivingEntity target : enemiesAt(owner, spot.add(0.0, 1.5, 0.0), first ? 3.8 : 3.0)) {
                blast(owner, PrimordialElement.FIRE, target, first ? 28.0F + 2.5F * power : 3.0F + 0.3F * power);
                target.igniteForSeconds(6.0F);
                if (first) {
                    push(target, spot, 0.3, 0.7);
                }
            }
        });
        return true;
    }

    private static boolean phoenixRush(ServerPlayer player, int power) {
        Vec3 start = player.position();
        if (!blink(player, lookTarget(player, 14.0).subtract(player.getLookAngle().scale(0.6)))) {
            return false;
        }
        Vec3 end = player.position();
        for (LivingEntity target : along(player, start, end, 2.0)) {
            blast(player, PrimordialElement.FIRE, target, 18.0F + 2.0F * power);
            target.igniteForSeconds(8.0F);
        }
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        line(player, ParticleTypes.FLAME, start.add(up), end.add(up));
        line(player, mote(PrimordialElement.FIRE), start.add(up.scale(0.4)), end.add(up.scale(0.4)));
        line(player, mote(PrimordialElement.FIRE), start.add(up.scale(1.6)), end.add(up.scale(1.6)));
        burst(player, mote(PrimordialElement.FIRE), 2.0, 40);
        heal(player, PrimordialElement.FIRE, player, 5.0F + power);
        cast(player, PrimordialElement.FIRE, 1.4F);
        return true;
    }

    /** Enemies that touch the way from one place to another. */
    private static List<LivingEntity> along(ServerPlayer player, Vec3 from, Vec3 to, double width) {
        Vec3 up = new Vec3(0.0, 0.9, 0.0);
        return enemiesAt(player, from.lerp(to, 0.5), from.distanceTo(to) / 2.0 + width).stream().filter(target -> {
            AABB reach = target.getBoundingBox().inflate(width);
            return reach.contains(from.add(up)) || reach.contains(to.add(up)) || reach.clip(from.add(up), to.add(up)).isPresent();
        }).toList();
    }

    private static boolean fallingStar(ServerPlayer player, int power) {
        LivingEntity aimed = aimedAt(player, 32.0);
        Vec3 center = ground(player, aimed != null ? aimed.position() : lookTarget(player, 32.0), 16);
        surge(player, PrimordialElement.FIRE);
        int[] count = {0};
        LastingEffects.start(player, "primordial_star", 100, 10, owner -> {
            int number = count[0]++;
            boolean last = number == 9;
            Vec3 spot = center;
            if (!last) {
                List<LivingEntity> targets = enemiesAt(owner, center, 10.0);
                spot = targets.isEmpty() ? center.add(owner.getRandom().nextGaussian() * 4.0, 0.0, owner.getRandom().nextGaussian() * 4.0)
                    : targets.get(owner.getRandom().nextInt(targets.size())).position();
                spot = ground(owner, spot, 6);
            }
            Vec3 sky = spot.add(last ? 2.0 : 5.0, 16.0, last ? 1.0 : 3.0);
            line(owner, ParticleTypes.FLAME, sky, spot);
            line(owner, mote(PrimordialElement.FIRE), sky.add(0.3, 0.0, 0.3), spot);
            double radius = last ? 8.0 : 3.5;
            at(owner, last ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION, spot.add(0.0, 0.5, 0.0), last ? 2 : 1, 0.5);
            at(owner, mote(PrimordialElement.FIRE), spot.add(0.0, 1.0, 0.0), last ? 220 : 45, radius / 3.0);
            ring(owner, ParticleTypes.FLAME, spot, radius);
            play(owner, spot, SoundEvents.GENERIC_EXPLODE.value(), last ? 3.0F : 1.3F, last ? 0.5F : 1.0F);
            for (LivingEntity target : enemiesAt(owner, spot, radius)) {
                blast(owner, PrimordialElement.FIRE, target, last ? 50.0F + 5.0F * power : 14.0F + 1.5F * power);
                target.igniteForSeconds(8.0F);
                push(target, spot, last ? 1.2 : 0.4, last ? 0.8 : 0.3);
            }
        });
        return true;
    }

    // --- Water -----------------------------------------------------------------------------------------------------

    private static boolean tidalWave(ServerPlayer player, int power) {
        Vec3 start = player.position();
        Vec3 way = facing(player);
        Vec3 side = new Vec3(-way.z, 0.0, way.x);
        Set<LivingEntity> hit = new HashSet<>();
        int[] step = {0};
        cast(player, PrimordialElement.WATER, 1.0F);
        player.clearFire();
        LastingEffects.start(player, "primordial_wave", 20, 1, owner -> {
            Vec3 front = start.add(way.scale(1.0 + 0.8 * step[0]++));
            for (double across = -3.5; across <= 3.5; across += 0.7) {
                Vec3 spot = front.add(side.scale(across));
                double height = 2.2 - Math.abs(across) * 0.3;
                owner.level().sendParticles(ParticleTypes.SPLASH, spot.x, spot.y + height, spot.z, 4, 0.2, 0.2, 0.2, 0.1);
                owner.level().sendParticles(mote(PrimordialElement.WATER), spot.x, spot.y + height * 0.6, spot.z, 2, 0.15, height * 0.3, 0.15, 0.01);
            }
            for (LivingEntity target : enemiesAt(owner, front.add(0.0, 1.0, 0.0), 4.0)) {
                Vec3 toward = target.position().subtract(front);
                if (Math.abs(toward.dot(side)) < 3.8 && Math.abs(toward.dot(way)) < 1.4 + target.getBbWidth() / 2.0 && hit.add(target)) {
                    target.clearFire();
                    blast(owner, PrimordialElement.WATER, target, 19.0F + 2.2F * power);
                    push(target, target.position().subtract(way), 1.5, 0.45);
                }
            }
        });
        return true;
    }

    private static boolean wellspring(ServerPlayer player, int power) {
        Vec3 center = player.position();
        cast(player, PrimordialElement.WATER, 0.8F);
        LastingEffects.start(player, "primordial_wellspring", 200, 20, owner -> {
            ring(owner, mote(PrimordialElement.WATER), center, 5.5);
            ring(owner, ParticleTypes.SPLASH, center.add(0.0, 0.2, 0.0), 3.0);
            at(owner, ParticleTypes.BUBBLE_POP, center.add(0.0, 1.0, 0.0), 14, 1.8);
            play(owner, center, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 0.8F, 1.2F);
            for (Player friend : friends(owner, 40.0)) {
                if (friend.position().distanceTo(center) < 6.0) {
                    heal(owner, PrimordialElement.WATER, friend, 2.5F + 0.4F * power);
                    friend.clearFire();
                    cleanse(friend);
                }
            }
            for (LivingEntity target : enemiesAt(owner, center, 5.5)) {
                effect(owner, target, MobEffects.SLOWNESS, 40, 1);
            }
        });
        return true;
    }

    private static void cleanse(LivingEntity target) {
        List.copyOf(target.getActiveEffects()).stream().filter(active -> active.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
            .forEach(active -> target.removeEffect(active.getEffect()));
    }

    private static boolean maelstrom(ServerPlayer player, int power) {
        LivingEntity aimed = aimedAt(player, 24.0);
        Vec3 center = ground(player, aimed != null ? aimed.position() : lookTarget(player, 24.0), 16);
        surge(player, PrimordialElement.WATER);
        int[] time = {0};
        LastingEffects.start(player, "primordial_maelstrom", 160, 2, owner -> {
            int now = time[0] += 2;
            for (int arm = 0; arm < 5; arm++) {
                for (double radius = 1.5; radius < 10.0; radius += 1.7) {
                    double angle = arm * Math.PI * 0.4 + now * 0.16 + radius * 0.35;
                    owner.level().sendParticles(arm % 2 == 0 ? mote(PrimordialElement.WATER) : ParticleTypes.SPLASH, center.x + Math.cos(angle) * radius,
                        center.y + 0.3 + radius * 0.22, center.z + Math.sin(angle) * radius, 1, 0.1, 0.1, 0.1, 0.0);
                }
            }
            boolean last = now >= 160;
            for (LivingEntity target : enemiesAt(owner, center, 10.0)) {
                if (last) {
                    blast(owner, PrimordialElement.WATER, target, 26.0F + 3.0F * power);
                    push(target, center, 0.8, 1.0);
                } else {
                    pull(target, center, 0.4, 0.02);
                    if (now % 10 == 0) {
                        blast(owner, PrimordialElement.WATER, target, 5.0F + 0.6F * power);
                    }
                }
            }
            if (now % 20 == 0) {
                play(owner, center, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.4F, 0.6F);
            }
            if (last) {
                column(owner, mote(PrimordialElement.WATER), center, 7.0, 160, 1.5);
                column(owner, ParticleTypes.SPLASH, center, 4.0, 160, 3.0);
            }
        });
        return true;
    }

    // --- Wind ------------------------------------------------------------------------------------------------------

    private static boolean skyBlades(ServerPlayer player, int power) {
        int[] number = {0};
        LastingEffects.start(player, "primordial_blades", 15, 5, owner -> {
            Vec3 look = owner.getLookAngle();
            Vec3 side = look.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
            double tilt = (number[0]++ - 1) * 0.6;
            Vec3 eye = owner.getEyePosition().subtract(0.0, 0.3, 0.0);
            for (double out = 1.5; out < 18.0; out += 1.5) {
                for (double across = -1.0; across <= 1.0; across += 0.25) {
                    Vec3 spot = eye.add(look.scale(out - Math.abs(across))).add(side.scale(across * 1.6)).add(0.0, across * tilt, 0.0);
                    owner.level().sendParticles(mote(PrimordialElement.WIND), spot.x, spot.y, spot.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            cast(owner, PrimordialElement.WIND, 1.0F + number[0] * 0.12F);
            for (LivingEntity target : enemiesInFront(owner, 18.0, 0.94)) {
                if (owner.hasLineOfSight(target)) {
                    blast(owner, PrimordialElement.WIND, target, 9.5F + 1.1F * power);
                    push(target, owner.position(), 0.25, 0.1);
                    at(owner, ParticleTypes.SWEEP_ATTACK, target.getBoundingBox().getCenter(), 1, 0.2);
                }
            }
        });
        return true;
    }

    private static boolean skyward(ServerPlayer player, int power) {
        for (LivingEntity target : enemies(player, 6.0)) {
            blast(player, PrimordialElement.WIND, target, 9.0F + power);
            push(target, player.position(), 0.3, 1.25);
        }
        Vec3 way = facing(player).scale(0.6);
        leap(player, new Vec3(way.x, 1.7, way.z));
        effect(player, player, MobEffects.SLOW_FALLING, 160, 0);
        effect(player, player, MobEffects.SPEED, 200, 1);
        burst(player, ParticleTypes.GUST, 1.0, 3);
        burst(player, mote(PrimordialElement.WIND), 3.0, 70);
        ring(player, ParticleTypes.CLOUD, player.position(), 2.5);
        cast(player, PrimordialElement.WIND, 0.7F);
        return true;
    }

    private static boolean heartOfTheStorm(ServerPlayer player, int power) {
        Vec3[] center = {player.position().add(facing(player).scale(4.0))};
        Vec3 way = facing(player);
        int[] time = {0};
        surge(player, PrimordialElement.WIND);
        LastingEffects.start(player, "primordial_tornado", 180, 2, owner -> {
            int now = time[0] += 2;
            // It hunts whoever is closest to it.
            LivingEntity prey = enemiesAt(owner, center[0], 14.0).stream().min(Comparator.comparingDouble(target -> target.distanceToSqr(center[0]))).orElse(null);
            Vec3 step = prey == null ? way.scale(0.35) : prey.position().subtract(center[0]).multiply(1.0, 0.0, 1.0);
            center[0] = ground(owner, center[0].add(step.length() > 0.5 ? step.normalize().scale(0.5) : step), 4);
            for (double height = 0.0; height < 9.0; height += 0.6) {
                double radius = 0.6 + height * 0.38;
                for (int arm = 0; arm < 3; arm++) {
                    double angle = now * 0.5 + height * 0.8 + arm * Math.PI * 2.0 / 3.0;
                    owner.level().sendParticles(arm == 0 ? ParticleTypes.CLOUD : mote(PrimordialElement.WIND), center[0].x + Math.cos(angle) * radius,
                        center[0].y + height, center[0].z + Math.sin(angle) * radius, 1, 0.05, 0.05, 0.05, 0.0);
                }
            }
            for (LivingEntity target : enemiesAt(owner, center[0].add(0.0, 3.0, 0.0), 6.5)) {
                Vec3 around = target.position().subtract(center[0]);
                pull(target, center[0].add(-around.z * 0.5, 3.0, around.x * 0.5), 0.55, target.getY() < center[0].y + 4.0 ? 0.16 : 0.03);
                if (now % 10 == 0) {
                    blast(owner, PrimordialElement.WIND, target, 7.0F + 0.8F * power);
                }
            }
            if (now % 20 == 0) {
                play(owner, center[0], SoundEvents.BREEZE_WHIRL, 1.8F, 0.6F);
            }
        });
        return true;
    }

    // --- Lightning -------------------------------------------------------------------------------------------------

    /** A crooked line of sparks. */
    private static void bolt(ServerPlayer player, Vec3 from, Vec3 to) {
        Vec3 last = from;
        int parts = Math.max(2, (int) (from.distanceTo(to) / 1.6));
        for (int part = 1; part <= parts; part++) {
            Vec3 next = from.lerp(to, (double) part / parts);
            if (part < parts) {
                next = next.add(player.getRandom().nextGaussian() * 0.35, player.getRandom().nextGaussian() * 0.35, player.getRandom().nextGaussian() * 0.35);
            }
            line(player, mote(PrimordialElement.LIGHTNING), last, next);
            line(player, ParticleTypes.ELECTRIC_SPARK, last, next);
            last = next;
        }
    }

    private static List<LivingEntity> chain(ServerPlayer player, @Nullable LivingEntity first, Vec3 from, int jumps, float damage) {
        List<LivingEntity> hit = new ArrayList<>();
        LivingEntity next = first;
        while (next != null && hit.size() < jumps) {
            Vec3 to = next.getBoundingBox().getCenter();
            bolt(player, from, to);
            at(player, ParticleTypes.ELECTRIC_SPARK, to, 16, 0.4);
            blast(player, PrimordialElement.LIGHTNING, next, damage);
            effect(player, next, MobEffects.SLOWNESS, 25, 4);
            hit.add(next);
            damage *= 0.9F;
            from = to;
            next = enemiesAt(player, to, 8.0).stream().filter(target -> !hit.contains(target) && target.hasLineOfSight(hit.getLast()))
                .min(Comparator.comparingDouble(target -> target.distanceToSqr(to))).orElse(null);
        }
        return hit;
    }

    private static boolean chainLightning(ServerPlayer player, int power) {
        LivingEntity first = aimedAt(player, 26.0);
        if (first == null) {
            return false;
        }
        cast(player, PrimordialElement.LIGHTNING, 1.0F);
        int jumps = Primordials.resonates(player, PrimordialElement.LIGHTNING) ? 10 : 6;
        chain(player, first, player.getEyePosition().subtract(0.0, 0.3, 0.0), jumps, 24.0F + 2.5F * power);
        return true;
    }

    private static boolean boltStep(ServerPlayer player, int power) {
        Vec3 start = player.position();
        if (!blink(player, lookTarget(player, 20.0).subtract(player.getLookAngle().scale(0.6)))) {
            return false;
        }
        Vec3 end = player.position();
        Set<LivingEntity> targets = new HashSet<>(enemiesAt(player, start, 4.0));
        targets.addAll(enemiesAt(player, end, 4.0));
        targets.addAll(along(player, start, end, 1.0));
        for (LivingEntity target : targets) {
            blast(player, PrimordialElement.LIGHTNING, target, 16.0F + 1.7F * power);
            effect(player, target, MobEffects.SLOWNESS, 30, 4);
        }
        bolt(player, start.add(0.0, 1.0, 0.0), end.add(0.0, 1.0, 0.0));
        ring(player, ParticleTypes.ELECTRIC_SPARK, start, 3.0);
        ring(player, ParticleTypes.ELECTRIC_SPARK, end, 3.0);
        effect(player, player, MobEffects.HASTE, 100, 1);
        cast(player, PrimordialElement.LIGHTNING, 1.5F);
        return true;
    }

    /** A bolt that is only there to be seen. */
    public static void flash(ServerLevel level, Vec3 spot) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(spot);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    private static boolean heavensVerdict(ServerPlayer player, int power) {
        surge(player, PrimordialElement.LIGHTNING);
        effect(player, player, MobEffects.SPEED, 200, 1);
        LastingEffects.start(player, "primordial_verdict", 200, 8, owner -> {
            ring(owner, ParticleTypes.ELECTRIC_SPARK, owner.position(), 1.6);
            List<LivingEntity> targets = enemies(owner, 17.0);
            if (targets.isEmpty()) {
                return;
            }
            LivingEntity target = targets.get(owner.getRandom().nextInt(targets.size()));
            flash(owner.level(), target.position());
            at(owner, mote(PrimordialElement.LIGHTNING), target.getBoundingBox().getCenter(), 25, 0.6);
            for (LivingEntity near : enemiesAt(owner, target.position(), 2.5)) {
                blast(owner, PrimordialElement.LIGHTNING, near, near == target ? 9.0F + 1.0F * power : 6.0F + 0.7F * power);
                effect(owner, near, MobEffects.SLOWNESS, 25, 4);
            }
        });
        return true;
    }

    // --- Dark ------------------------------------------------------------------------------------------------------

    private static boolean graspingDark(ServerPlayer player, int power) {
        List<LivingEntity> held = enemiesInFront(player, 13.0, 0.6).stream().filter(player::hasLineOfSight).limit(6).toList();
        if (held.isEmpty()) {
            return false;
        }
        cast(player, PrimordialElement.DARK, 1.0F);
        LastingEffects.start(player, "primordial_grasp", 60, 10, owner -> {
            for (LivingEntity target : held) {
                if (!target.isAlive() || target.level() != owner.level()) {
                    continue;
                }
                effect(owner, target, MobEffects.SLOWNESS, 15, 6);
                if (blast(owner, PrimordialElement.DARK, target, 5.5F + 0.7F * power)) {
                    heal(owner, PrimordialElement.DARK, owner, 1.0F + 0.1F * power);
                }
                column(owner, mote(PrimordialElement.DARK), target.position(), target.getBbHeight(), 9, 0.4);
                line(owner, mote(PrimordialElement.DARK), target.getBoundingBox().getCenter(), owner.position().add(0.0, 1.0, 0.0));
            }
        });
        return true;
    }

    private static boolean walkUnseen(ServerPlayer player, int power) {
        int ticks = 140 + 6 * power;
        effect(player, player, MobEffects.INVISIBILITY, ticks, 0);
        effect(player, player, MobEffects.SPEED, ticks, 1);
        player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), mob -> mob.getTarget() == player && !isBoss(mob)).forEach(mob -> mob.setTarget(null));
        LastingEffects.start(player, UNSEEN, ticks, 10, owner -> at(owner, mote(PrimordialElement.DARK), owner.position().add(0.0, 0.1, 0.0), 2, 0.2));
        burst(player, mote(PrimordialElement.DARK), 2.0, 60);
        burst(player, ParticleTypes.LARGE_SMOKE, 1.5, 25);
        cast(player, PrimordialElement.DARK, 1.4F);
        return true;
    }

    private static boolean devouringNight(ServerPlayer player, int power) {
        LivingEntity aimed = aimedAt(player, 18.0);
        Vec3 center = (aimed != null ? aimed.position() : lookTarget(player, 18.0)).add(0.0, 1.6, 0.0);
        int[] time = {0};
        surge(player, PrimordialElement.DARK);
        LastingEffects.start(player, "primordial_night", 120, 2, owner -> {
            int now = time[0] += 2;
            boolean last = now >= 120;
            at(owner, ParticleTypes.SQUID_INK, center, 6, 0.35);
            for (int point = 0; point < 14; point++) {
                double angle = point * Math.PI / 7.0 + now * 0.2;
                double radius = 1.0 + (point * 37 % 9) - (now % 10) * 0.1;
                owner.level().sendParticles(mote(PrimordialElement.DARK), center.x + Math.cos(angle) * radius, center.y + Math.sin(angle * 3.0) * 0.8, center.z + Math.sin(angle) * radius,
                    0, -Math.cos(angle), 0.0, -Math.sin(angle), 0.25);
            }
            for (LivingEntity target : enemiesAt(owner, center, 9.5)) {
                if (!last) {
                    pull(target, center.subtract(0.0, 1.0, 0.0), 0.5, 0.05);
                    if (now % 10 == 0) {
                        blast(owner, PrimordialElement.DARK, target, 6.0F + 0.7F * power);
                        effect(owner, target, MobEffects.BLINDNESS, 40, 0);
                    }
                } else if (target instanceof Player || isBoss(target) || target.getHealth() > target.getMaxHealth() * EXECUTE_BELOW) {
                    blast(owner, PrimordialElement.DARK, target, 34.0F + 4.0F * power);
                } else {
                    // What is weak enough does not come back out.
                    blast(owner, PrimordialElement.DARK, target, target.getMaxHealth() * 20.0F);
                }
            }
            if (now % 20 == 0) {
                play(owner, center, SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.6F);
            }
            if (last) {
                at(owner, mote(PrimordialElement.DARK), center, 200, 2.5);
                at(owner, ParticleTypes.SONIC_BOOM, center, 1, 0.0);
                play(owner, center, SoundEvents.WARDEN_SONIC_BOOM, 1.6F, 0.6F);
            }
        });
        return true;
    }

    // --- Light -----------------------------------------------------------------------------------------------------

    private static boolean lanceOfDawn(ServerPlayer player, int power) {
        Vec3 from = player.getEyePosition().subtract(0.0, 0.25, 0.0);
        Vec3 to = lookTarget(player, 30.0);
        cast(player, PrimordialElement.LIGHT, 1.0F);
        line(player, mote(PrimordialElement.LIGHT), from, to);
        line(player, ParticleTypes.END_ROD, from, to);
        at(player, mote(PrimordialElement.LIGHT), to, 30, 0.6);
        for (LivingEntity target : enemiesAt(player, from.lerp(to, 0.5), from.distanceTo(to) / 2.0 + 1.0)) {
            AABB reach = target.getBoundingBox().inflate(0.9);
            if (reach.contains(from) || reach.clip(from, to).isPresent()) {
                blast(player, PrimordialElement.LIGHT, target, 26.0F + 2.7F * power);
                effect(player, target, MobEffects.GLOWING, 160, 0);
                effect(player, target, MobEffects.BLINDNESS, 60, 0);
            }
        }
        for (Player friend : friends(player, 30.0)) {
            if (friend != player && friend.getBoundingBox().inflate(1.2).clip(from, to).isPresent()) {
                heal(player, PrimordialElement.LIGHT, friend, 8.0F + power);
            }
        }
        return true;
    }

    private static boolean aegisOfMorning(ServerPlayer player, int power) {
        for (Player friend : friends(player, 12.0)) {
            heal(player, PrimordialElement.LIGHT, friend, 9.0F + 1.2F * power);
            cleanse(friend);
            effect(player, friend, MobEffects.ABSORPTION, 300, 2);
            effect(player, friend, MobEffects.RESISTANCE, 160, 0);
            ring(player, mote(PrimordialElement.LIGHT), friend.position(), 1.4);
            column(player, ParticleTypes.END_ROD, friend.position(), 2.2, 12, 0.4);
        }
        cast(player, PrimordialElement.LIGHT, 0.8F);
        return true;
    }

    private static boolean lastDawn(ServerPlayer player, int power) {
        surge(player, PrimordialElement.LIGHT);
        int[] pulse = {0};
        LastingEffects.start(player, "primordial_dawn", 100, 20, owner -> {
            boolean last = ++pulse[0] == 5;
            double radius = 6.0 + pulse[0] * 2.0;
            ring(owner, mote(PrimordialElement.LIGHT), owner.position().add(0.0, 0.3, 0.0), radius);
            ring(owner, ParticleTypes.END_ROD, owner.position(), radius * 0.6);
            for (LivingEntity target : enemies(owner, radius)) {
                column(owner, mote(PrimordialElement.LIGHT), target.position(), 7.0, 30, 0.3);
                column(owner, ParticleTypes.END_ROD, target.position(), 8.0, 10, 0.15);
                blast(owner, PrimordialElement.LIGHT, target, last ? 30.0F + 3.5F * power : 11.0F + 1.2F * power);
                effect(owner, target, MobEffects.WEAKNESS, 100, 1);
            }
            for (Player friend : friends(owner, radius)) {
                heal(owner, PrimordialElement.LIGHT, friend, 4.0F + 0.4F * power);
                if (last) {
                    effect(owner, friend, MobEffects.REGENERATION, 200, 1);
                }
            }
            play(owner, owner.position(), SoundEvents.BEACON_POWER_SELECT, 1.6F, 0.9F + 0.1F * pulse[0]);
        });
        return true;
    }

    // --- Special attacks -------------------------------------------------------------------------------------------

    /** What the fourth full strike in a row sets free. */
    static void special(ServerPlayer player, PrimordialElement element, LivingEntity target) {
        int power = Math.max(0, (Progression.get(player).level() - 40) / 2);
        Vec3 spot = target.position();
        Vec3 middle = target.getBoundingBox().getCenter();
        play(player, spot, ModSounds.primordialStrike(element), 1.3F, 1.0F);
        switch (element) {
            case EARTH -> {
                ring(player, pieces(Blocks.DEEPSLATE), spot, 1.5);
                ring(player, pieces(Blocks.DEEPSLATE), spot, 3.0);
                at(player, mote(element), middle, 30, 1.2);
                for (LivingEntity near : enemiesAt(player, spot, 3.8)) {
                    blast(player, element, near, 13.0F + 1.4F * power);
                    push(near, player.position(), 0.2, 0.55);
                    effect(player, near, MobEffects.SLOWNESS, 40, 5);
                }
            }
            case FIRE -> {
                at(player, ParticleTypes.LAVA, middle, 14, 0.5);
                at(player, mote(element), middle, 60, 1.1);
                for (LivingEntity near : enemiesAt(player, spot, 3.5)) {
                    blast(player, element, near, 14.0F + 1.5F * power);
                    near.igniteForSeconds(8.0F);
                }
            }
            case WATER -> {
                column(player, mote(element), spot, 5.0, 60, 0.5);
                column(player, ParticleTypes.SPLASH, spot, 3.0, 60, 0.8);
                for (LivingEntity near : enemiesAt(player, spot, 3.0)) {
                    blast(player, element, near, 11.0F + 1.2F * power);
                    push(near, player.position(), 0.1, 0.95);
                }
                heal(player, element, player, 3.0F);
            }
            case WIND -> {
                Vec3 end = player.position().add(facing(player).scale(9.0));
                line(player, ParticleTypes.CLOUD, player.position().add(0.0, 1.0, 0.0), end.add(0.0, 1.0, 0.0));
                line(player, mote(element), player.position().add(0.0, 1.3, 0.0), end.add(0.0, 1.3, 0.0));
                for (LivingEntity near : along(player, player.position(), end, 1.3)) {
                    blast(player, element, near, 11.0F + 1.2F * power);
                    push(near, player.position(), 1.1, 0.3);
                }
            }
            case LIGHTNING -> {
                flash(player.level(), spot);
                chain(player, target, middle.add(0.0, 8.0, 0.0), Primordials.resonates(player, element) ? 5 : 3, 13.0F + 1.4F * power);
            }
            case DARK -> {
                at(player, mote(element), middle, 45, 0.7);
                at(player, ParticleTypes.SQUID_INK, middle, 12, 0.4);
                if (blast(player, element, target, 15.0F + 1.6F * power)) {
                    heal(player, element, player, 5.0F + 0.5F * power);
                }
                effect(player, target, MobEffects.WITHER, 100, 1);
                effect(player, target, MobEffects.BLINDNESS, 60, 0);
            }
            case LIGHT -> {
                column(player, mote(element), spot, 7.0, 50, 0.35);
                column(player, ParticleTypes.END_ROD, spot, 8.0, 25, 0.2);
                for (LivingEntity near : enemiesAt(player, spot, 3.5)) {
                    blast(player, element, near, 12.0F + 1.3F * power);
                    effect(player, near, MobEffects.GLOWING, 100, 0);
                }
                friends(player, 8.0).forEach(friend -> heal(player, element, friend, 3.0F));
            }
        }
    }
}
