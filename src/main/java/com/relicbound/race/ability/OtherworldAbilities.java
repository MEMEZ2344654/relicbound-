package com.relicbound.race.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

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
import static com.relicbound.race.ability.RacialAbility.magic;
import static com.relicbound.race.ability.RacialAbility.push;
import static com.relicbound.race.ability.RacialAbility.ring;
import static com.relicbound.race.ability.RacialAbility.sound;

/** Abilities of demons, angels, spirits and tieflings. */
final class OtherworldAbilities {
    private OtherworldAbilities() {
    }

    static void register(Consumer<RacialAbility> register) {
        register.accept(new RacialAbility("hellfire", 16, OtherworldAbilities::hellfire));
        register.accept(new RacialAbility("infernal_chains", 24, OtherworldAbilities::infernalChains));
        register.accept(new RacialAbility("demon_lords_wrath", 85, OtherworldAbilities::demonLordsWrath));
        register.accept(new RacialAbility("healing_light", 24, OtherworldAbilities::healingLight));
        register.accept(new RacialAbility("wings_of_grace", 26, OtherworldAbilities::wingsOfGrace));
        register.accept(new RacialAbility("judgement", 75, OtherworldAbilities::judgement));
        register.accept(new RacialAbility("phase_step", 8, OtherworldAbilities::phaseStep));
        register.accept(new RacialAbility("elemental_burst", 18, OtherworldAbilities::elementalBurst));
        register.accept(new RacialAbility("world_song", 80, OtherworldAbilities::worldSong));
        register.accept(new RacialAbility("hellish_rebuke", 14, OtherworldAbilities::hellishRebuke));
        register.accept(new RacialAbility("devils_bargain", 45, OtherworldAbilities::devilsBargain));
        register.accept(new RacialAbility("infernal_gate", 60, OtherworldAbilities::infernalGate));
    }

    private static boolean hellfire(ServerPlayer player, int power) {
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        for (LivingEntity target : enemiesInFront(player, 9.0, 0.6)) {
            magic(player, target, 7.0F + 1.5F * power);
            target.igniteForSeconds(5.0F);
        }
        for (int step = 1; step < 10; step++) {
            Vec3 spot = player.position().add(facing.scale(step)).add(0.0, 0.4, 0.0);
            player.level().sendParticles(ParticleTypes.FLAME, spot.x, spot.y, spot.z, 14, step * 0.2, 0.4, step * 0.2, 0.03);
        }
        sound(player, SoundEvents.BLAZE_SHOOT, 0.6F);
        return true;
    }

    private static boolean infernalChains(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemies(player, 11.0).stream().filter(player::hasLineOfSight).limit(5).toList();
        if (targets.isEmpty()) {
            return false;
        }
        for (LivingEntity target : targets) {
            line(player, ParticleTypes.CRIT, player.position().add(0.0, 1.0, 0.0), target.getBoundingBox().getCenter());
            magic(player, target, 5.0F + power);
            push(target, player.position(), -Math.min(1.4, target.distanceTo(player) * 0.18), 0.25);
            effect(player, target, MobEffects.SLOWNESS, 60, 3);
        }
        sound(player, SoundEvents.CHAIN_PLACE, 0.6F);
        return true;
    }

    private static boolean demonLordsWrath(ServerPlayer player, int power) {
        int ticks = 200 + 10 * power;
        effect(player, player, MobEffects.STRENGTH, ticks, 1);
        effect(player, player, MobEffects.FIRE_RESISTANCE, ticks, 0);
        effect(player, player, MobEffects.SPEED, ticks, 0);
        LastingEffects.start(player, "demon_lords_wrath", ticks, 15, owner -> {
            for (LivingEntity target : enemies(owner, 5.0)) {
                magic(owner, target, 3.0F + 0.6F * power);
                target.igniteForSeconds(3.0F);
            }
            ring(owner, ParticleTypes.FLAME, owner.position(), 5.0);
        });
        burst(player, ParticleTypes.LAVA, 3.0, 40);
        sound(player, SoundEvents.WITHER_SPAWN, 0.8F);
        return true;
    }

    private static boolean healingLight(ServerPlayer player, int power) {
        friends(player, 9.0).forEach(friend -> {
            friend.heal(4.0F + power);
            at(player, ParticleTypes.END_ROD, friend.position().add(0.0, 1.0, 0.0), 14, 0.5);
        });
        enemies(player, 9.0).stream().filter(target -> target.getType().is(EntityTypeTags.UNDEAD)).forEach(target -> {
            magic(player, target, 8.0F + 2.0F * power);
            target.igniteForSeconds(3.0F);
        });
        sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.3F);
        return true;
    }

    private static boolean wingsOfGrace(ServerPlayer player, int power) {
        Vec3 look = player.getLookAngle();
        leap(player, new Vec3(look.x * 0.5, 1.25, look.z * 0.5));
        int ticks = 120 + 15 * power;
        effect(player, player, MobEffects.SLOW_FALLING, ticks, 0);
        LastingEffects.start(player, "wings_of_grace", ticks, 2, owner -> {
            if (owner.onGround() || owner.isInWater()) {
                return;
            }
            // Glides where the player looks. Sneaking lets them sink faster.
            Vec3 aim = Vec3.directionFromRotation(0.0F, owner.getYRot());
            Vec3 motion = owner.getDeltaMovement();
            owner.setDeltaMovement(motion.x * 0.9 + aim.x * 0.07, owner.isShiftKeyDown() ? -0.4 : Math.max(motion.y, -0.08), motion.z * 0.9 + aim.z * 0.07);
            owner.hurtMarked = true;
            at(owner, ParticleTypes.END_ROD, owner.position().add(0.0, 1.0, 0.0), 1, 0.4);
        });
        burst(player, ParticleTypes.CLOUD, 1.5, 30);
        sound(player, SoundEvents.ENDER_DRAGON_FLAP, 1.5F);
        return true;
    }

    private static boolean judgement(ServerPlayer player, int power) {
        List<LivingEntity> targets = enemies(player, 14.0).stream().limit(8).toList();
        if (targets.isEmpty()) {
            return false;
        }
        targets.forEach(target -> {
            line(player, ParticleTypes.END_ROD, target.position(), target.position().add(0.0, 9.0, 0.0));
            magic(player, target, (target.getType().is(EntityTypeTags.UNDEAD) ? 20.0F : 13.0F) + 2.5F * power);
            effect(player, target, MobEffects.GLOWING, 100, 0);
            effect(player, target, MobEffects.SLOWNESS, 60, 2);
        });
        friends(player, 14.0).forEach(friend -> effect(player, friend, MobEffects.REGENERATION, 100, 1));
        sound(player, SoundEvents.BEACON_ACTIVATE, 1.6F);
        sound(player, SoundEvents.TRIDENT_THUNDER, 1.4F);
        return true;
    }

    private static boolean phaseStep(ServerPlayer player, int power) {
        Vec3 start = player.position();
        if (!blink(player, player.position().add(player.getLookAngle().scale(7.0 + 0.5 * power)))) {
            return false;
        }
        line(player, ParticleTypes.GLOW, start.add(0.0, 1.0, 0.0), player.position().add(0.0, 1.0, 0.0));
        burst(player, ParticleTypes.GLOW, 1.2, 20);
        sound(player, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.5F);
        return true;
    }

    private static boolean elementalBurst(ServerPlayer player, int power) {
        int element = player.level().dimension() == Level.NETHER ? 0 : player.isInWaterOrRain() ? 1 : player.getRandom().nextInt(3);
        List<LivingEntity> targets = enemies(player, 7.0);
        for (LivingEntity target : targets) {
            magic(player, target, 7.0F + 1.5F * power);
            switch (element) {
                case 0 -> target.igniteForSeconds(5.0F);
                case 1 -> effect(player, target, MobEffects.SLOWNESS, 80, 3);
                default -> effect(player, target, MobEffects.WEAKNESS, 100, 1);
            }
            push(target, player.position(), 0.5, 0.2);
        }
        burst(player, element == 0 ? ParticleTypes.FLAME : element == 1 ? ParticleTypes.SNOWFLAKE : ParticleTypes.ELECTRIC_SPARK, 5.0, 120);
        sound(player, element == 0 ? SoundEvents.BLAZE_SHOOT : element == 1 ? SoundEvents.PLAYER_HURT_FREEZE : SoundEvents.BREEZE_SHOOT, 1.0F);
        return true;
    }

    private static boolean worldSong(ServerPlayer player, int power) {
        Vec3 center = player.position();
        LastingEffects.start(player, "world_song", 200, 20, owner -> {
            owner.level().getEntitiesOfClass(Player.class, AABB.ofSize(center, 14.0, 8.0, 14.0)).stream()
                .filter(friend -> friend == owner || friend.isAlliedTo(owner) || !owner.canHarmPlayer(friend)).forEach(friend -> friend.heal(1.5F + 0.2F * power));
            enemiesAt(owner, center, 7.0).forEach(target -> {
                magic(owner, target, 3.0F + 0.8F * power);
                effect(owner, target, MobEffects.SLOWNESS, 30, 1);
            });
            ring(owner, ParticleTypes.GLOW, center, 7.0);
            at(owner, ParticleTypes.NOTE, center.add(0.0, 1.5, 0.0), 8, 2.5);
            owner.level().playSound(null, BlockPos.containing(center), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 0.6F + owner.getRandom().nextFloat());
        });
        sound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8F);
        return true;
    }

    private static boolean hellishRebuke(ServerPlayer player, int power) {
        LivingEntity attacker = player.getLastHurtByMob();
        if (attacker == null || !attacker.isAlive() || attacker.distanceTo(player) > 20.0F || player.tickCount - player.getLastHurtByMobTimestamp() > 100) {
            return false;
        }
        magic(player, attacker, 9.0F + 2.0F * power);
        attacker.igniteForSeconds(6.0F);
        line(player, ParticleTypes.FLAME, player.position().add(0.0, 1.2, 0.0), attacker.getBoundingBox().getCenter());
        at(player, ParticleTypes.LAVA, attacker.getBoundingBox().getCenter(), 14, 0.4);
        sound(player, SoundEvents.BLAZE_SHOOT, 0.8F);
        return true;
    }

    private static boolean devilsBargain(ServerPlayer player, int power) {
        float price = player.getMaxHealth() * 0.25F;
        if (player.getHealth() <= price + 1.0F) {
            return false;
        }
        player.setHealth(player.getHealth() - price);
        int ticks = 200 + 15 * power;
        effect(player, player, MobEffects.STRENGTH, ticks, 1);
        effect(player, player, MobEffects.SPEED, ticks, 1);
        effect(player, player, MobEffects.HASTE, ticks, 1);
        burst(player, new DustParticleOptions(0xE03A5A, 1.4F), 1.5, 50);
        sound(player, SoundEvents.WITCH_CELEBRATE, 0.7F);
        return true;
    }

    private static boolean infernalGate(ServerPlayer player, int power) {
        Vec3 start = player.position();
        Vec3 goal = lookTarget(player, 24.0);
        if (!blink(player, goal)) {
            return false;
        }
        for (Vec3 gate : List.of(start, player.position())) {
            for (LivingEntity target : enemiesAt(player, gate, 5.0)) {
                magic(player, target, 13.0F + 2.0F * power);
                target.igniteForSeconds(6.0F);
                push(target, gate, 0.8, 0.4);
            }
            ring(player, ParticleTypes.FLAME, gate, 4.0);
            at(player, ParticleTypes.LAVA, gate.add(0.0, 0.5, 0.0), 40, 1.5);
        }
        sound(player, SoundEvents.GENERIC_EXPLODE, 0.8F);
        return true;
    }
}
