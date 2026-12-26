package com.relicbound.race.ability;

import com.relicbound.progression.ProgressionEvents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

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
import static com.relicbound.race.ability.RacialAbility.leap;
import static com.relicbound.race.ability.RacialAbility.line;
import static com.relicbound.race.ability.RacialAbility.lookTarget;
import static com.relicbound.race.ability.RacialAbility.magic;
import static com.relicbound.race.ability.RacialAbility.push;
import static com.relicbound.race.ability.RacialAbility.ring;
import static com.relicbound.race.ability.RacialAbility.sound;
import static com.relicbound.race.ability.RacialAbility.strike;

/** Abilities of vampires, the undead, slimes and fire dragonborn. */
final class MonsterAbilities {
    private MonsterAbilities() {
    }

    static void register(Consumer<RacialAbility> register) {
        register.accept(new RacialAbility("dragon_breath", 16, MonsterAbilities::dragonBreath));
        register.accept(new RacialAbility("wing_buffet", 24, MonsterAbilities::wingBuffet));
        register.accept(new RacialAbility("sovereign_roar", 70, MonsterAbilities::sovereignRoar));
        register.accept(new RacialAbility("blood_drain", 14, MonsterAbilities::bloodDrain));
        register.accept(new RacialAbility("bat_form", 22, MonsterAbilities::batForm));
        register.accept(new RacialAbility("crimson_night", 75, MonsterAbilities::crimsonNight));
        register.accept(new RacialAbility("bone_ward", 28, MonsterAbilities::boneWard));
        register.accept(new RacialAbility("grave_grasp", 24, MonsterAbilities::graveGrasp));
        register.accept(new RacialAbility("refuse_death", 120, MonsterAbilities::refuseDeath));
        register.accept(new RacialAbility("acid_spit", 10, MonsterAbilities::acidSpit));
        register.accept(new RacialAbility("split", 26, MonsterAbilities::split));
        register.accept(new RacialAbility("devour", 40, MonsterAbilities::devour));
    }

    private static boolean dragonBreath(ServerPlayer player, int power) {
        sound(player, SoundEvents.ENDER_DRAGON_GROWL, 1.5F);
        LastingEffects.start(player, "dragon_breath", 32, 4, owner -> {
            Vec3 look = owner.getLookAngle();
            for (int step = 1; step < 12; step++) {
                Vec3 spot = owner.getEyePosition().add(look.scale(step * 0.9)).subtract(0.0, 0.3, 0.0);
                owner.level().sendParticles(ParticleTypes.FLAME, spot.x, spot.y, spot.z, 5, step * 0.1, step * 0.08, step * 0.1, 0.02);
            }
            for (LivingEntity target : enemiesInFront(owner, 10.0, 0.72)) {
                if (owner.hasLineOfSight(target)) {
                    magic(owner, target, 3.0F + 0.6F * power);
                    target.igniteForSeconds(4.0F);
                }
            }
            owner.level().playSound(null, owner.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.6F, 0.7F);
        });
        return true;
    }

    private static boolean wingBuffet(ServerPlayer player, int power) {
        for (LivingEntity target : enemies(player, 7.0)) {
            strike(player, target, 5.0F + power);
            target.igniteForSeconds(4.0F);
            push(target, player.position(), 1.3, 0.5);
        }
        Vec3 look = player.getLookAngle();
        leap(player, new Vec3(look.x * 0.6, 1.0, look.z * 0.6));
        effect(player, player, MobEffects.SLOW_FALLING, 60, 0);
        burst(player, ParticleTypes.FLAME, 5.0, 80);
        player.level().sendParticles(ParticleTypes.GUST_EMITTER_LARGE, player.getX(), player.getY(), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        sound(player, SoundEvents.ENDER_DRAGON_FLAP, 0.8F);
        return true;
    }

    private static boolean sovereignRoar(ServerPlayer player, int power) {
        for (LivingEntity target : enemies(player, 14.0)) {
            magic(player, target, 12.0F + 2.0F * power);
            target.igniteForSeconds(8.0F);
            effect(player, target, MobEffects.SLOWNESS, 80, 5);
            effect(player, target, MobEffects.WEAKNESS, 160, 1);
            push(target, player.position(), 0.9, 0.3);
        }
        effect(player, player, MobEffects.RESISTANCE, 160, 1);
        burst(player, ParticleTypes.FLAME, 7.0, 160);
        ring(player, ParticleTypes.FLAME, player.position(), 6.0);
        sound(player, SoundEvents.ENDER_DRAGON_GROWL, 0.7F);
        return true;
    }

    private static boolean bloodDrain(ServerPlayer player, int power) {
        LivingEntity target = aimedAt(player, 7.0);
        if (target == null || !magic(player, target, 6.0F + 1.5F * power)) {
            return false;
        }
        player.heal(3.0F + 0.75F * power);
        effect(player, target, MobEffects.SLOWNESS, 40, 1);
        line(player, new DustParticleOptions(0xC01028, 1.2F), target.getBoundingBox().getCenter(), player.position().add(0.0, 1.2, 0.0));
        sound(player, SoundEvents.HONEY_DRINK, 0.7F);
        return true;
    }

    private static boolean batForm(ServerPlayer player, int power) {
        Vec3 start = player.position();
        at(player, ParticleTypes.SQUID_INK, start.add(0.0, 1.0, 0.0), 40, 0.4);
        if (!blink(player, lookTarget(player, 12.0 + power).subtract(0.0, 0.5, 0.0))) {
            return false;
        }
        line(player, ParticleTypes.SMOKE, start.add(0.0, 1.0, 0.0), player.position().add(0.0, 1.0, 0.0));
        at(player, ParticleTypes.SQUID_INK, player.position().add(0.0, 1.0, 0.0), 40, 0.4);
        effect(player, player, MobEffects.INVISIBILITY, 30, 0);
        effect(player, player, MobEffects.SLOW_FALLING, 40, 0);
        sound(player, SoundEvents.BAT_TAKEOFF, 0.8F);
        return true;
    }

    private static boolean crimsonNight(ServerPlayer player, int power) {
        Vec3 center = player.position();
        LastingEffects.start(player, "crimson_night", 160, 20, owner -> {
            List<LivingEntity> targets = enemiesAt(owner, center, 8.0);
            targets.forEach(target -> {
                magic(owner, target, 4.0F + power);
                effect(owner, target, MobEffects.DARKNESS, 40, 0);
                line(owner, new DustParticleOptions(0xC01028, 0.8F), target.getBoundingBox().getCenter(), owner.position().add(0.0, 1.0, 0.0));
            });
            owner.heal(Math.min(5, targets.size()) * 1.0F);
            ring(owner, new DustParticleOptions(0x8A0A1C, 1.5F), center, 8.0);
        });
        ring(player, new DustParticleOptions(0x8A0A1C, 1.5F), center, 8.0);
        sound(player, SoundEvents.WITHER_AMBIENT, 0.6F);
        return true;
    }

    private static boolean boneWard(ServerPlayer player, int power) {
        int ticks = 160 + 15 * power;
        effect(player, player, MobEffects.ABSORPTION, ticks, 1 + power / 4);
        LastingEffects.start(player, "bone_ward", ticks, 10, owner -> {
            for (LivingEntity target : enemies(owner, 2.3)) {
                magic(owner, target, 2.0F + 0.4F * power);
            }
            ring(owner, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), owner.position().add(0.0, 0.8, 0.0), 1.4);
        });
        sound(player, SoundEvents.SKELETON_AMBIENT, 0.6F);
        return true;
    }

    private static boolean graveGrasp(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemies(player, 9.0);
        if (targets.isEmpty()) {
            return false;
        }
        targets.forEach(target -> {
            magic(player, target, 5.0F + power);
            effect(player, target, MobEffects.SLOWNESS, 60 + 10 * power, 5);
            effect(player, target, MobEffects.WITHER, 80, 0);
            at(player, ParticleTypes.SOUL, target.position().add(0.0, 0.2, 0.0), 12, 0.4);
        });
        sound(player, SoundEvents.SOUL_ESCAPE, 0.6F);
        return true;
    }

    private static boolean refuseDeath(ServerPlayer player, int power) {
        int ticks = 200 + 10 * power;
        UndyingGuard.start(player, ticks);
        LastingEffects.start(player, "refuse_death", ticks, 6, owner -> burst(owner, ParticleTypes.SOUL_FIRE_FLAME, 1.2, 5));
        sound(player, SoundEvents.WITHER_SPAWN, 1.6F);
        return true;
    }

    private static boolean acidSpit(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemiesInFront(player, 8.0, 0.75).stream().filter(player::hasLineOfSight).toList();
        targets.forEach(target -> {
            magic(player, target, 5.0F + power);
            effect(player, target, MobEffects.WEAKNESS, 80, 0);
            effect(player, target, MobEffects.SLOWNESS, 80, 1);
            effect(player, target, MobEffects.POISON, 60 + 10 * power, 0);
        });
        Vec3 look = player.getLookAngle();
        line(player, ParticleTypes.ITEM_SLIME, player.getEyePosition(), player.getEyePosition().add(look.scale(8.0)));
        sound(player, SoundEvents.SLIME_ATTACK, 0.8F);
        return true;
    }

    private static boolean split(ServerPlayer player, int power) {
        Vec3 behind = player.position().subtract(Vec3.directionFromRotation(0.0F, player.getYRot()).scale(6.0));
        Vec3 left = player.position();
        enemies(player, 4.0).forEach(target -> {
            effect(player, target, MobEffects.SLOWNESS, 100, 4);
            magic(player, target, 4.0F + power);
        });
        at(player, ParticleTypes.ITEM_SLIME, left.add(0.0, 0.8, 0.0), 80, 0.6);
        player.getActiveEffects().stream().map(MobEffectInstance::getEffect).filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL).toList()
            .forEach(player::removeEffect);
        player.heal(3.0F + power);
        player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0), mob -> mob.getTarget() == player).forEach(mob -> mob.setTarget(null));
        blink(player, behind);
        sound(player, SoundEvents.SLIME_SQUISH, 0.6F);
        return true;
    }

    private static boolean devour(ServerPlayer player, int power) {
        LivingEntity target = aimedAt(player, 5.0);
        if (target == null) {
            return false;
        }
        boolean boss = target.getType().is(ProgressionEvents.BOSSES) || target instanceof Player;
        boolean weak = target.getHealth() < target.getMaxHealth() * (0.25F + 0.02F * power);
        float bite = !boss && weak ? target.getHealth() + target.getAbsorptionAmount() + 1.0F : 12.0F + 2.0F * power;
        if (!magic(player, target, !boss && weak ? bite * 4.0F : bite)) {
            return false;
        }
        if (!target.isAlive()) {
            player.heal(8.0F);
            player.getFoodData().eat(6, 0.6F);
            effect(player, player, MobEffects.STRENGTH, 200, 1);
            effect(player, player, MobEffects.RESISTANCE, 200, 0);
        }
        at(player, ParticleTypes.ITEM_SLIME, target.getBoundingBox().getCenter(), 60, 0.6);
        sound(player, SoundEvents.PLAYER_BURP, 0.6F);
        return true;
    }
}
