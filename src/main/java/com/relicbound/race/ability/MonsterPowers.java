package com.relicbound.race.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.relicbound.race.ability.Moves.allies;
import static com.relicbound.race.ability.Moves.aura;
import static com.relicbound.race.ability.Moves.beam;
import static com.relicbound.race.ability.Moves.cleanse;
import static com.relicbound.race.ability.Moves.cone;
import static com.relicbound.race.ability.Moves.confuse;
import static com.relicbound.race.ability.Moves.curse;
import static com.relicbound.race.ability.Moves.cut;
import static com.relicbound.race.ability.Moves.dash;
import static com.relicbound.race.ability.Moves.drain;
import static com.relicbound.race.ability.Moves.dust;
import static com.relicbound.race.ability.Moves.field;
import static com.relicbound.race.ability.Moves.finish;
import static com.relicbound.race.ability.Moves.hunters;
import static com.relicbound.race.ability.Moves.hurt;
import static com.relicbound.race.ability.Moves.knock;
import static com.relicbound.race.ability.Moves.mend;
import static com.relicbound.race.ability.Moves.noise;
import static com.relicbound.race.ability.Moves.nova;
import static com.relicbound.race.ability.Moves.pieces;
import static com.relicbound.race.ability.Moves.power;
import static com.relicbound.race.ability.Moves.pull;
import static com.relicbound.race.ability.Moves.rain;
import static com.relicbound.race.ability.Moves.self;
import static com.relicbound.race.ability.Moves.show;
import static com.relicbound.race.ability.Moves.slam;
import static com.relicbound.race.ability.Moves.undying;
import static com.relicbound.race.ability.Moves.vanish;
import static com.relicbound.race.ability.Moves.wave;

/** What the undead, slimes and vampires can learn in their trees. The numbers are damage and additional damage per level of the power. */
final class MonsterPowers {
    private MonsterPowers() {
    }

    static void register(Consumer<RacialAbility> register) {
        // --- Undead ---
        register.accept(power("bone_spear", 4,
            beam(20, pieces(Blocks.BONE_BLOCK), hurt(10, 1.7), curse(MobEffects.SLOWNESS, 2, 2)),
            noise(SoundEvents.SKELETON_STEP, 0.5),
            noise(SoundEvents.TRIDENT_THROW, 0.7)));
        register.accept(power("soul_harvest", 9,
            nova(8, ParticleTypes.SCULK_SOUL, hurt(8, 1.4), drain(2, 0.25), pull(1)),
            noise(SoundEvents.SOUL_ESCAPE, 0.7)));
        register.accept(power("plague_cloud", 12,
            aura(6, 8, dust(0x6A8A3A), hurt(4, 0.8), curse(MobEffects.WITHER, 3, 1), curse(MobEffects.WEAKNESS, 3, 0)),
            noise(SoundEvents.ZOMBIE_VILLAGER_CURE, 0.5)));
        register.accept(power("death_march", 15,
            cleanse(),
            allies(14, MobEffects.RESISTANCE, 10, 1),
            allies(14, MobEffects.SPEED, 10, 1),
            show(ParticleTypes.SOUL, 2, 50),
            noise(SoundEvents.WITHER_AMBIENT, 1.4)));
        register.accept(power("army_of_bones", 15,
            hunters(17, 10, ParticleTypes.SOUL_FIRE_FLAME, hurt(9, 1.6), curse(MobEffects.WITHER, 2, 0)),
            noise(SoundEvents.WITHER_SKELETON_AMBIENT, 0.5)));
        register.accept(power("reapers_feast", 45,
            undying(8),
            nova(14, ParticleTypes.SOUL_FIRE_FLAME, finish(28, 4), drain(4, 0.4), curse(MobEffects.WITHER, 8, 2)),
            hunters(16, 8, ParticleTypes.SCULK_SOUL, finish(8, 1.4)),
            noise(SoundEvents.WITHER_SPAWN, 0.6)));

        // --- Slime ---
        register.accept(power("goo_wave", 6,
            wave(9, ParticleTypes.ITEM_SLIME, hurt(7, 1.2), curse(MobEffects.SLOWNESS, 5, 3)),
            noise(SoundEvents.SLIME_SQUISH, 0.6)));
        register.accept(power("sticky_trap", 8,
            field(16, 4.5, 8, ParticleTypes.ITEM_SLIME, hurt(3, 0.7), curse(MobEffects.SLOWNESS, 2, 5)),
            noise(SoundEvents.HONEY_BLOCK_PLACE, 0.6)));
        register.accept(power("bouncy_castle", 7,
            slam(1.45, 0.6, 6, ParticleTypes.ITEM_SLIME, cut(15, 2.3), knock(1.1, 0.9)),
            noise(SoundEvents.SLIME_JUMP, 0.6)));
        register.accept(power("regrow", 15,
            cleanse(),
            mend(1, ParticleTypes.ITEM_SLIME, 10, 1),
            self(MobEffects.ABSORPTION, 20, 3),
            noise(SoundEvents.HONEY_DRINK, 0.6)));
        register.accept(power("acid_rain", 12,
            rain(24, 6.5, 7, dust(0x9CF04A), hurt(8, 1.4), curse(MobEffects.POISON, 4, 1), curse(MobEffects.WEAKNESS, 4, 1)),
            noise(SoundEvents.BREWING_STAND_BREW, 0.6)));
        register.accept(power("gelatinous_titan", 42,
            self(MobEffects.RESISTANCE, 12, 2),
            self(MobEffects.ABSORPTION, 15, 4),
            aura(9, 12, ParticleTypes.ITEM_SLIME, pull(0.9), hurt(8, 1.5), drain(0.6, 0.04)),
            noise(SoundEvents.SLIME_BLOCK_BREAK, 0.4)));

        // --- Vampire ---
        register.accept(power("blood_lance", 4,
            beam(18, dust(0xC01028), hurt(9, 1.6), drain(2, 0.25)),
            noise(SoundEvents.TRIDENT_THROW, 0.8)));
        register.accept(power("swarm_of_bats", 13,
            hunters(15, 8, dust(0x3A1A3A), hurt(5, 1), drain(0.8, 0.05)),
            noise(SoundEvents.BAT_AMBIENT, 0.8)));
        register.accept(power("mesmerize", 11,
            cone(12, 0.6, dust(0xE05070), curse(MobEffects.SLOWNESS, 5, 6), curse(MobEffects.WEAKNESS, 7, 2), curse(MobEffects.BLINDNESS, 4, 0), confuse()),
            noise(SoundEvents.ILLUSIONER_CAST_SPELL, 0.6)));
        register.accept(power("mist_walk", 9,
            dash(18, ParticleTypes.CAMPFIRE_COSY_SMOKE, hurt(8, 1.3)),
            vanish(5),
            mend(1, ParticleTypes.HEART, 5, 0.6),
            noise(SoundEvents.BAT_TAKEOFF, 0.6)));
        register.accept(power("blood_moon", 14,
            rain(24, 7, 7, dust(0xD01030), hurt(8, 1.5), drain(0.8, 0.05)),
            self(MobEffects.STRENGTH, 8, 1),
            noise(SoundEvents.WITHER_AMBIENT, 0.5)));
        register.accept(power("lord_of_crimson", 45,
            undying(12),
            self(MobEffects.STRENGTH, 12, 2),
            self(MobEffects.SPEED, 12, 2),
            aura(9, 12, dust(0xE01030), hurt(8, 1.5), drain(0.8, 0.05), curse(MobEffects.DARKNESS, 2, 0)),
            nova(12, ParticleTypes.SQUID_INK, hurt(16, 2.5), curse(MobEffects.SLOWNESS, 4, 4)),
            noise(SoundEvents.WITHER_SPAWN, 0.9)));
    }
}
