package com.relicbound.race.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;

import java.util.function.Consumer;

import static com.relicbound.race.ability.Moves.allies;
import static com.relicbound.race.ability.Moves.aura;
import static com.relicbound.race.ability.Moves.beam;
import static com.relicbound.race.ability.Moves.bolt;
import static com.relicbound.race.ability.Moves.burn;
import static com.relicbound.race.ability.Moves.chain;
import static com.relicbound.race.ability.Moves.cleanse;
import static com.relicbound.race.ability.Moves.cone;
import static com.relicbound.race.ability.Moves.confuse;
import static com.relicbound.race.ability.Moves.curse;
import static com.relicbound.race.ability.Moves.drain;
import static com.relicbound.race.ability.Moves.field;
import static com.relicbound.race.ability.Moves.freeze;
import static com.relicbound.race.ability.Moves.hunters;
import static com.relicbound.race.ability.Moves.hurt;
import static com.relicbound.race.ability.Moves.knock;
import static com.relicbound.race.ability.Moves.mend;
import static com.relicbound.race.ability.Moves.meteor;
import static com.relicbound.race.ability.Moves.noise;
import static com.relicbound.race.ability.Moves.nova;
import static com.relicbound.race.ability.Moves.power;
import static com.relicbound.race.ability.Moves.pull;
import static com.relicbound.race.ability.Moves.rain;
import static com.relicbound.race.ability.Moves.self;
import static com.relicbound.race.ability.Moves.spring;
import static com.relicbound.race.ability.Moves.undying;
import static com.relicbound.race.ability.Moves.wave;

/** What tieflings, demons, angels and spirits can learn in their trees. The numbers are damage and additional damage per level of the power. */
final class OtherworldPowers {
    private OtherworldPowers() {
    }

    static void register(Consumer<RacialAbility> register) {
        // --- Tiefling ---
        register.accept(power("cinder_whip", 4,
            cone(9, 0.4, ParticleTypes.FLAME, hurt(8, 1.4), burn(4), pull(1.3)),
            noise(SoundEvents.BLAZE_SHOOT, 1.4)));
        register.accept(power("hex_of_misfortune", 7,
            bolt(24, ParticleTypes.WITCH, hurt(8, 1.4), curse(MobEffects.WITHER, 8, 2), curse(MobEffects.WEAKNESS, 10, 2), curse(MobEffects.SLOWNESS, 6, 2), curse(MobEffects.GLOWING, 10, 0)),
            noise(SoundEvents.EVOKER_PREPARE_ATTACK, 0.8)));
        register.accept(power("burning_halo", 10,
            aura(4.8, 7, ParticleTypes.SMALL_FLAME, hurt(6, 1.1), burn(3)),
            self(MobEffects.FIRE_RESISTANCE, 10, 0),
            noise(SoundEvents.FIRECHARGE_USE, 0.6)));
        register.accept(power("silver_tongue", 14,
            allies(14, MobEffects.STRENGTH, 10, 1),
            allies(14, MobEffects.SPEED, 10, 1),
            nova(12, ParticleTypes.NOTE, curse(MobEffects.WEAKNESS, 8, 2), confuse()),
            noise(SoundEvents.WITCH_CELEBRATE, 1.2)));
        register.accept(power("soul_pact", 11,
            chain(22, 7, ParticleTypes.SOUL_FIRE_FLAME, hurt(13, 2.1), burn(5), drain(2, 0.2), curse(MobEffects.SLOWNESS, 3, 4)),
            noise(SoundEvents.CHAIN_PLACE, 0.5)));
        register.accept(power("gates_of_the_abyss", 42,
            rain(28, 10, 9, ParticleTypes.LAVA, hurt(11, 2), burn(8), curse(MobEffects.SLOWNESS, 2, 1)),
            wave(12, ParticleTypes.SOUL_FIRE_FLAME, hurt(18, 2.8), knock(1, 0.5)),
            self(MobEffects.FIRE_RESISTANCE, 20, 0),
            noise(SoundEvents.END_PORTAL_SPAWN, 0.8)));

        // --- Demon ---
        register.accept(power("brimstone_bolt", 3,
            bolt(24, ParticleTypes.FLAME, hurt(10, 1.8), burn(6), knock(0.5, 0.2)),
            noise(SoundEvents.GHAST_SHOOT, 0.7)));
        register.accept(power("dreadful_presence", 12,
            nova(9, ParticleTypes.LARGE_SMOKE, hurt(4, 0.8), knock(1.2, 0.3), curse(MobEffects.WEAKNESS, 7, 2), curse(MobEffects.SLOWNESS, 5, 2)),
            noise(SoundEvents.WARDEN_LISTENING_ANGRY, 0.6)));
        register.accept(power("magma_eruption", 9,
            wave(11, ParticleTypes.LAVA, hurt(13, 2.1), burn(8), knock(0.3, 0.8)),
            noise(SoundEvents.LAVA_POP, 0.5),
            noise(SoundEvents.GENERIC_EXPLODE, 0.7)));
        register.accept(power("pact_of_ruin", 16,
            self(MobEffects.STRENGTH, 10, 2),
            self(MobEffects.SPEED, 10, 0),
            aura(3.5, 10, ParticleTypes.FLAME, hurt(4, 0.8), burn(4)),
            noise(SoundEvents.BLAZE_AMBIENT, 0.5)));
        register.accept(power("hellstorm", 13,
            rain(26, 7.5, 7, ParticleTypes.FLAME, hurt(9, 1.7), burn(6)),
            noise(SoundEvents.ENDER_DRAGON_SHOOT, 0.6)));
        register.accept(power("apocalypse", 45,
            self(MobEffects.FIRE_RESISTANCE, 20, 0),
            meteor(36, 11, ParticleTypes.LAVA, hurt(38, 5), burn(12), knock(1.4, 0.8)),
            field(0, 11, 9, ParticleTypes.FLAME, hurt(7, 1.3), burn(5)),
            self(MobEffects.RESISTANCE, 10, 1),
            noise(SoundEvents.ENDER_DRAGON_DEATH, 1.6)));

        // --- Angel ---
        register.accept(power("holy_lance", 4,
            beam(24, ParticleTypes.END_ROD, hurt(10, 1.7), curse(MobEffects.GLOWING, 6, 0)),
            noise(SoundEvents.BEACON_POWER_SELECT, 1.8)));
        register.accept(power("sanctuary", 15,
            spring(7, 10, ParticleTypes.END_ROD, 3, 0.3),
            field(0, 7, 10, ParticleTypes.WAX_OFF, hurt(2, 0.4), curse(MobEffects.SLOWNESS, 2, 3)),
            noise(SoundEvents.BEACON_ACTIVATE, 1.3)));
        register.accept(power("radiant_burst", 8,
            nova(9, ParticleTypes.FIREWORK, hurt(12, 2), curse(MobEffects.BLINDNESS, 4, 0), knock(1.1, 0.4)),
            noise(SoundEvents.FIREWORK_ROCKET_BLAST, 0.8)));
        register.accept(power("guardian_angel", 30,
            undying(10),
            mend(12, ParticleTypes.HEART, 8, 0.8),
            allies(12, MobEffects.REGENERATION, 8, 1),
            noise(SoundEvents.TOTEM_USE, 1.4)));
        register.accept(power("choir_of_blades", 14,
            hunters(18, 9, ParticleTypes.ENCHANTED_HIT, hurt(9, 1.6)),
            noise(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4)));
        register.accept(power("final_dawn", 45,
            cleanse(),
            mend(20, ParticleTypes.END_ROD, 20, 2),
            allies(20, MobEffects.RESISTANCE, 10, 1),
            wave(18, ParticleTypes.FIREWORK, hurt(28, 4), burn(8), curse(MobEffects.BLINDNESS, 6, 0)),
            rain(1, 14, 6, ParticleTypes.END_ROD, hurt(6, 1.1)),
            noise(SoundEvents.BEACON_ACTIVATE, 0.6),
            noise(SoundEvents.TRIDENT_THUNDER, 1.2)));

        // --- Spirit ---
        register.accept(power("wisp_swarm", 8,
            hunters(15, 6, ParticleTypes.GLOW, hurt(5, 0.9)),
            noise(SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 1.2)));
        register.accept(power("tidal_pulse", 8,
            wave(11, ParticleTypes.SPLASH, hurt(9, 1.6), knock(1.3, 0.4), curse(MobEffects.SLOWNESS, 3, 1)),
            cleanse(),
            noise(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.7)));
        register.accept(power("gale_prison", 11,
            field(20, 4.5, 4, ParticleTypes.CLOUD, hurt(5, 1), curse(MobEffects.LEVITATION, 1, 1)),
            noise(SoundEvents.BREEZE_WHIRL, 0.8)));
        register.accept(power("mend_the_weave", 14,
            cleanse(),
            mend(14, ParticleTypes.GLOW, 9, 0.9),
            allies(14, MobEffects.ABSORPTION, 15, 1),
            noise(SoundEvents.ALLAY_THROW, 0.7)));
        register.accept(power("ley_line", 11,
            beam(36, ParticleTypes.REVERSE_PORTAL, hurt(22, 3.1), curse(MobEffects.GLOWING, 8, 0), curse(MobEffects.WEAKNESS, 6, 1)),
            noise(SoundEvents.WARDEN_SONIC_BOOM, 1.4)));
        register.accept(power("soul_of_the_world", 42,
            wave(16, ParticleTypes.SNOWFLAKE, hurt(12, 1.8), freeze()),
            rain(1, 13, 9, ParticleTypes.FLAME, hurt(6, 1.1), burn(4)),
            hunters(18, 9, ParticleTypes.ELECTRIC_SPARK, hurt(9, 1.6)),
            spring(10, 9, ParticleTypes.GLOW, 3, 0.3),
            noise(SoundEvents.CONDUIT_ACTIVATE, 0.7)));
    }
}
