package com.relicbound.race.ability;

import com.relicbound.race.BeastForms;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

import static com.relicbound.race.ability.RacialAbility.at;
import static com.relicbound.race.ability.RacialAbility.blink;
import static com.relicbound.race.ability.RacialAbility.burst;
import static com.relicbound.race.ability.RacialAbility.effect;
import static com.relicbound.race.ability.RacialAbility.enemies;
import static com.relicbound.race.ability.RacialAbility.friends;
import static com.relicbound.race.ability.RacialAbility.leap;
import static com.relicbound.race.ability.RacialAbility.push;
import static com.relicbound.race.ability.RacialAbility.ring;
import static com.relicbound.race.ability.RacialAbility.sound;
import static com.relicbound.race.ability.RacialAbility.strike;

/** Forms and moves of beastfolk. Their cooldowns are short, because they cost stamina. */
final class BeastAbilities {
    private BeastAbilities() {
    }

    static void register(Consumer<RacialAbility> register) {
        register.accept(new RacialAbility("half_beast", 2, BeastForms.Form.HALF));
        register.accept(new RacialAbility("were_form", 2, BeastForms.Form.FULL));
        register.accept(new RacialAbility("feral_howl", 12, BeastAbilities::feralHowl));
        register.accept(new RacialAbility("bear_slam", 6, BeastAbilities::bearSlam));
        register.accept(new RacialAbility("pounce", 4, BeastAbilities::pounce));
        register.accept(new RacialAbility("fox_trick", 6, BeastAbilities::foxTrick));
    }

    private static boolean pounce(ServerPlayer player, int power) {
        Vec3 look = player.getLookAngle();
        leap(player, new Vec3(look.x * 1.3, 0.5, look.z * 1.3));
        LastingEffects.start(player, "pounce", 20, 1, owner -> {
            List<LivingEntity> targets = enemies(owner, 1.6);
            if (!targets.isEmpty()) {
                LivingEntity target = targets.getFirst();
                strike(owner, target, 7.0F + 1.5F * power);
                effect(owner, target, MobEffects.SLOWNESS, 40, 2);
                at(owner, ParticleTypes.SWEEP_ATTACK, target.getBoundingBox().getCenter(), 3, 0.4);
                sound(owner, SoundEvents.PLAYER_ATTACK_CRIT, 0.8F);
                LastingEffects.stop(owner, "pounce");
            }
        });
        sound(player, SoundEvents.FOX_AGGRO, 0.8F);
        return true;
    }

    private static boolean feralHowl(ServerPlayer player, int power) {
        for (Player friend : friends(player, 16.0)) {
            effect(player, friend, MobEffects.SPEED, 160 + 20 * power, 1);
            effect(player, friend, MobEffects.HASTE, 160 + 20 * power, 0);
        }
        player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(32.0), entity -> entity != player && entity.isAlive())
            .forEach(entity -> effect(player, entity, MobEffects.GLOWING, 160, 0));
        ring(player, ParticleTypes.CRIT, player.position(), 4.0);
        sound(player, SoundEvents.WARDEN_ANGRY, 1.8F);
        return true;
    }

    private static boolean bearSlam(ServerPlayer player, int power) {
        for (LivingEntity target : enemies(player, 5.5)) {
            strike(player, target, 8.0F + 1.6F * power);
            effect(player, target, MobEffects.SLOWNESS, 40, 4);
            push(target, player.position(), 0.5, 0.45);
        }
        burst(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()), 5.0, 120);
        ring(player, ParticleTypes.CRIT, player.position(), 3.5);
        sound(player, SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.8F);
        return true;
    }

    /** Slips past the enemy unseen. */
    private static boolean foxTrick(ServerPlayer player, int power) {
        List<LivingEntity> fooled = enemies(player, 12.0);
        burst(player, ParticleTypes.POOF, 1.2, 30);
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        blink(player, player.position().add(facing.scale(7.0 + 0.5 * power)).add(0.0, 0.2, 0.0));
        effect(player, player, MobEffects.INVISIBILITY, 50 + 5 * power, 0);
        effect(player, player, MobEffects.SPEED, 80, 1);
        for (LivingEntity target : fooled) {
            effect(player, target, MobEffects.WEAKNESS, 80, 0);
            if (target instanceof Mob mob && mob.getTarget() == player) {
                mob.setTarget(null);
            }
        }
        burst(player, ParticleTypes.POOF, 1.2, 15);
        sound(player, SoundEvents.FOX_SCREECH, 1.2F);
        return true;
    }
}
