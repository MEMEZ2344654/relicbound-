package com.relicbound.race.ability;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

import static com.relicbound.race.ability.RacialAbility.aimedAt;
import static com.relicbound.race.ability.RacialAbility.at;
import static com.relicbound.race.ability.RacialAbility.blink;
import static com.relicbound.race.ability.RacialAbility.burst;
import static com.relicbound.race.ability.RacialAbility.effect;
import static com.relicbound.race.ability.RacialAbility.enemies;
import static com.relicbound.race.ability.RacialAbility.enemiesAt;
import static com.relicbound.race.ability.RacialAbility.enemiesInFront;
import static com.relicbound.race.ability.RacialAbility.friends;
import static com.relicbound.race.ability.RacialAbility.line;
import static com.relicbound.race.ability.RacialAbility.lookTarget;
import static com.relicbound.race.ability.RacialAbility.magic;
import static com.relicbound.race.ability.RacialAbility.ring;
import static com.relicbound.race.ability.RacialAbility.sound;

/** Abilities of ice and lightning dragonborn. */
final class ElementAbilities {
    private static final int FROZEN_TICKS = 60;
    private static final int ARC_TARGETS = 5;
    private static final double ARC_RANGE = 6.0;

    private ElementAbilities() {
    }

    static void register(Consumer<RacialAbility> register) {
        register.accept(new RacialAbility("frost_breath", 16, ElementAbilities::frostBreath));
        register.accept(new RacialAbility("glacial_ward", 32, ElementAbilities::glacialWard));
        register.accept(new RacialAbility("absolute_zero", 75, ElementAbilities::absoluteZero));
        register.accept(new RacialAbility("arc_breath", 13, ElementAbilities::arcBreath));
        register.accept(new RacialAbility("thunder_dash", 15, ElementAbilities::thunderDash));
        register.accept(new RacialAbility("storm_sovereign", 75, ElementAbilities::stormSovereign));
    }

    // --- Ice -------------------------------------------------------------------------------------------------------

    /** Slows a target and lets it freeze like in powder snow. Things that cannot freeze are only slowed. */
    private static void chill(ServerPlayer player, LivingEntity target, int ticks, int strength) {
        effect(player, target, MobEffects.SLOWNESS, ticks, strength);
        target.clearFire();
        if (target.canFreeze()) {
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + FROZEN_TICKS));
        }
    }

    private static boolean frostBreath(ServerPlayer player, int power) {
        sound(player, SoundEvents.ENDER_DRAGON_GROWL, 1.8F);
        LastingEffects.start(player, "frost_breath", 32, 4, owner -> {
            Vec3 look = owner.getLookAngle();
            for (int step = 1; step < 12; step++) {
                Vec3 spot = owner.getEyePosition().add(look.scale(step * 0.9)).subtract(0.0, 0.3, 0.0);
                owner.level().sendParticles(ParticleTypes.SNOWFLAKE, spot.x, spot.y, spot.z, 6, step * 0.1, step * 0.08, step * 0.1, 0.02);
            }
            for (LivingEntity target : enemiesInFront(owner, 10.0, 0.72)) {
                if (owner.hasLineOfSight(target)) {
                    magic(owner, target, 2.5F + 0.5F * power);
                    chill(owner, target, 70, 2);
                }
            }
            owner.level().playSound(null, owner.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 0.6F, 0.7F);
        });
        return true;
    }

    private static boolean glacialWard(ServerPlayer player, int power) {
        int ticks = 160 + 12 * power;
        player.clearFire();
        effect(player, player, MobEffects.ABSORPTION, ticks, 1 + power / 4);
        effect(player, player, MobEffects.RESISTANCE, ticks, 0);
        LastingEffects.start(player, "glacial_ward", ticks, 10, owner -> {
            for (LivingEntity target : enemies(owner, 3.0)) {
                magic(owner, target, 1.5F + 0.3F * power);
                chill(owner, target, 40, 1);
            }
            ring(owner, ParticleTypes.SNOWFLAKE, owner.position().add(0.0, 0.7, 0.0), 1.6);
        });
        burst(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()), 2.0, 60);
        sound(player, SoundEvents.GLASS_PLACE, 0.6F);
        return true;
    }

    private static boolean absoluteZero(ServerPlayer player, int power) {
        for (LivingEntity target : enemies(player, 12.0)) {
            magic(player, target, 11.0F + 2.0F * power);
            chill(player, target, 100, 6);
            effect(player, target, MobEffects.WEAKNESS, 160, 1);
            at(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()), target.getBoundingBox().getCenter(), 25, 0.4);
        }
        for (Player friend : friends(player, 12.0)) {
            friend.clearFire();
        }
        for (double radius = 2.0; radius <= 12.0; radius += 2.5) {
            ring(player, ParticleTypes.SNOWFLAKE, player.position(), radius);
        }
        sound(player, SoundEvents.GLASS_BREAK, 0.5F);
        sound(player, SoundEvents.ENDER_DRAGON_GROWL, 1.2F);
        return true;
    }

    // --- Lightning -------------------------------------------------------------------------------------------------

    /** Jumps from enemy to enemy and gets a little weaker each time. */
    private static boolean arcBreath(ServerPlayer player, int power) {
        LivingEntity next = aimedAt(player, 20.0);
        if (next == null) {
            return false;
        }
        List<LivingEntity> hit = new ArrayList<>();
        Vec3 from = player.getEyePosition().subtract(0.0, 0.3, 0.0);
        float damage = 9.0F + 1.6F * power;
        while (next != null && hit.size() < ARC_TARGETS) {
            Vec3 to = next.getBoundingBox().getCenter();
            line(player, ParticleTypes.ELECTRIC_SPARK, from, to);
            at(player, ParticleTypes.ELECTRIC_SPARK, to, 12, 0.3);
            magic(player, next, damage);
            hit.add(next);
            damage *= 0.85F;
            from = to;
            next = enemiesAt(player, to, ARC_RANGE).stream().filter(target -> !hit.contains(target) && target.hasLineOfSight(hit.getLast()))
                .min(Comparator.comparingDouble(target -> target.distanceToSqr(to))).orElse(null);
        }
        sound(player, SoundEvents.TRIDENT_THUNDER, 1.8F);
        return true;
    }

    private static boolean thunderDash(ServerPlayer player, int power) {
        Vec3 start = player.position();
        if (!blink(player, lookTarget(player, 10.0 + 0.5 * power).subtract(0.0, 0.5, 0.0))) {
            return false;
        }
        Vec3 end = player.position();
        for (LivingEntity target : enemiesAt(player, start.lerp(end, 0.5), start.distanceTo(end) / 2.0 + 2.0)) {
            AABB reach = target.getBoundingBox().inflate(1.4);
            Vec3 up = new Vec3(0.0, 0.9, 0.0);
            if (reach.contains(start.add(up)) || reach.contains(end.add(up)) || reach.clip(start.add(up), end.add(up)).isPresent()) {
                magic(player, target, 7.0F + 1.3F * power);
                effect(player, target, MobEffects.SLOWNESS, 30, 3);
            }
        }
        effect(player, player, MobEffects.SPEED, 80, 1);
        line(player, ParticleTypes.ELECTRIC_SPARK, start.add(0.0, 0.9, 0.0), end.add(0.0, 0.9, 0.0));
        burst(player, ParticleTypes.ELECTRIC_SPARK, 1.5, 30);
        sound(player, SoundEvents.TRIDENT_THUNDER, 1.5F);
        return true;
    }

    private static boolean stormSovereign(ServerPlayer player, int power) {
        effect(player, player, MobEffects.SPEED, 200, 1);
        effect(player, player, MobEffects.HASTE, 200, 1);
        LastingEffects.start(player, "storm_sovereign", 200, 10, owner -> {
            ring(owner, ParticleTypes.ELECTRIC_SPARK, owner.position(), 1.5);
            List<LivingEntity> targets = enemies(owner, 13.0);
            if (targets.isEmpty()) {
                return;
            }
            LivingEntity target = targets.get(owner.getRandom().nextInt(targets.size()));
            line(owner, ParticleTypes.ELECTRIC_SPARK, target.position().add(0.0, 9.0, 0.0), target.position());
            at(owner, ParticleTypes.ELECTRIC_SPARK, target.getBoundingBox().getCenter(), 10, 0.4);
            magic(owner, target, 6.0F + power);
            owner.level().playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.7F, 1.4F);
        });
        burst(player, ParticleTypes.ELECTRIC_SPARK, 3.0, 80);
        sound(player, SoundEvents.TRIDENT_THUNDER, 0.8F);
        return true;
    }
}
