package com.relicbound.race.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.relicbound.race.ability.Moves.aura;
import static com.relicbound.race.ability.Moves.burn;
import static com.relicbound.race.ability.Moves.chain;
import static com.relicbound.race.ability.Moves.cone;
import static com.relicbound.race.ability.Moves.curse;
import static com.relicbound.race.ability.Moves.cut;
import static com.relicbound.race.ability.Moves.dash;
import static com.relicbound.race.ability.Moves.field;
import static com.relicbound.race.ability.Moves.freeze;
import static com.relicbound.race.ability.Moves.hunters;
import static com.relicbound.race.ability.Moves.hurt;
import static com.relicbound.race.ability.Moves.knock;
import static com.relicbound.race.ability.Moves.meteor;
import static com.relicbound.race.ability.Moves.noise;
import static com.relicbound.race.ability.Moves.nova;
import static com.relicbound.race.ability.Moves.pieces;
import static com.relicbound.race.ability.Moves.power;
import static com.relicbound.race.ability.Moves.rain;
import static com.relicbound.race.ability.Moves.self;
import static com.relicbound.race.ability.Moves.slam;
import static com.relicbound.race.ability.Moves.wave;

/** What fire, ice and lightning dragonborn can learn in their trees. The numbers are damage and additional damage per level of the power. */
final class DragonPowers {
    private DragonPowers() {
    }

    static void register(Consumer<RacialAbility> register) {
        // --- Fire dragonborn ---
        register.accept(power("fire_bomb", 5,
            meteor(28, 4.2, ParticleTypes.FLAME, hurt(12, 1.9), burn(6), knock(0.7, 0.4)),
            noise(SoundEvents.GHAST_SHOOT, 0.6)));
        register.accept(power("ember_dive", 7,
            slam(1.3, 1.1, 6, ParticleTypes.FLAME, cut(13, 2.1), burn(6), knock(0.9, 0.5)),
            noise(SoundEvents.ENDER_DRAGON_FLAP, 0.7)));
        register.accept(power("cinder_storm", 11,
            rain(26, 6.5, 6, ParticleTypes.SMALL_FLAME, hurt(8, 1.4), burn(4)),
            noise(SoundEvents.FIRE_AMBIENT, 0.6)));
        register.accept(power("molten_scales", 15,
            self(MobEffects.RESISTANCE, 10, 1),
            self(MobEffects.FIRE_RESISTANCE, 20, 0),
            aura(3.6, 10, ParticleTypes.LAVA, hurt(5, 1), burn(4)),
            noise(SoundEvents.LAVA_AMBIENT, 0.6)));
        register.accept(power("sea_of_flames", 13,
            wave(14, ParticleTypes.FLAME, hurt(18, 2.7), burn(10)),
            field(0, 9, 6, ParticleTypes.SMALL_FLAME, hurt(4, 0.8), burn(3)),
            noise(SoundEvents.ENDER_DRAGON_SHOOT, 0.5)));
        register.accept(power("dragonfall", 45,
            self(MobEffects.STRENGTH, 12, 2),
            meteor(40, 11, ParticleTypes.LAVA, hurt(40, 5.2), burn(12), knock(1.5, 0.9)),
            rain(40, 11, 8, ParticleTypes.FLAME, hurt(8, 1.5), burn(6)),
            noise(SoundEvents.ENDER_DRAGON_GROWL, 0.5)));

        // --- Ice dragonborn ---
        register.accept(power("ice_spikes", 4,
            cone(10, 0.4, pieces(Blocks.BLUE_ICE), hurt(9, 1.6), freeze(), knock(0.1, 0.4)),
            noise(SoundEvents.GLASS_BREAK, 0.7)));
        register.accept(power("frost_nova", 8,
            nova(8, ParticleTypes.SNOWFLAKE, hurt(8, 1.4), freeze(), curse(MobEffects.SLOWNESS, 5, 3)),
            noise(SoundEvents.PLAYER_HURT_FREEZE, 0.6)));
        register.accept(power("blizzard", 12,
            rain(26, 7, 8, ParticleTypes.SNOWFLAKE, hurt(6, 1.1), freeze()),
            noise(SoundEvents.BREEZE_WIND_CHARGE_BURST, 0.5)));
        register.accept(power("glacier_rush", 7,
            dash(16, ParticleTypes.SNOWFLAKE, hurt(11, 1.8), freeze()),
            self(MobEffects.SPEED, 5, 1),
            self(MobEffects.ABSORPTION, 10, 1),
            noise(SoundEvents.GLASS_STEP, 0.5)));
        register.accept(power("frozen_comet", 13,
            meteor(32, 7, ParticleTypes.SNOWFLAKE, hurt(24, 3.2), freeze(), freeze(), knock(0.6, 0.5)),
            noise(SoundEvents.ELDER_GUARDIAN_CURSE, 1.4)));
        register.accept(power("endless_winter", 45,
            self(MobEffects.RESISTANCE, 12, 2),
            wave(17, pieces(Blocks.BLUE_ICE), hurt(26, 3.8), freeze(), freeze(), freeze()),
            aura(11, 12, ParticleTypes.SNOWFLAKE, hurt(6, 1.2), freeze()),
            noise(SoundEvents.WITHER_SPAWN, 1.8)));

        // --- Lightning dragonborn ---
        register.accept(power("forked_bolt", 4,
            chain(22, 6, ParticleTypes.ELECTRIC_SPARK, hurt(9, 1.5), curse(MobEffects.SLOWNESS, 1, 3)),
            noise(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.4)));
        register.accept(power("static_field", 9,
            aura(5, 7, ParticleTypes.ELECTRIC_SPARK, hurt(6, 1.1), curse(MobEffects.SLOWNESS, 0.5, 4)),
            noise(SoundEvents.BEE_LOOP_AGGRESSIVE, 0.6)));
        register.accept(power("thunderclap", 10,
            wave(12, ParticleTypes.ELECTRIC_SPARK, hurt(13, 2.1), knock(1.2, 0.6), curse(MobEffects.NAUSEA, 4, 0), curse(MobEffects.SLOWNESS, 3, 3)),
            noise(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.2)));
        register.accept(power("storm_rider", 7,
            dash(22, ParticleTypes.ELECTRIC_SPARK, hurt(11, 1.8)),
            self(MobEffects.SPEED, 7, 2),
            self(MobEffects.HASTE, 7, 1),
            noise(SoundEvents.TRIDENT_RIPTIDE_3, 1.2)));
        register.accept(power("skyfall_spear", 12,
            meteor(36, 6, ParticleTypes.ELECTRIC_SPARK, hurt(25, 3.3), knock(1, 0.7), curse(MobEffects.SLOWNESS, 3, 5)),
            noise(SoundEvents.TRIDENT_THUNDER, 0.8)));
        register.accept(power("wrath_of_the_tempest", 45,
            self(MobEffects.SPEED, 12, 2),
            self(MobEffects.HASTE, 12, 2),
            hunters(24, 12, ParticleTypes.ELECTRIC_SPARK, hurt(13, 2.4), curse(MobEffects.SLOWNESS, 1, 3)),
            rain(30, 11, 10, ParticleTypes.ELECTRIC_SPARK, hurt(7, 1.3)),
            nova(12, ParticleTypes.ELECTRIC_SPARK, hurt(18, 2.6), knock(1.4, 0.6)),
            noise(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6)));
    }
}
