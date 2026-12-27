package com.relicbound.race.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.relicbound.race.ability.Moves.allies;
import static com.relicbound.race.ability.Moves.bolt;
import static com.relicbound.race.ability.Moves.cleanse;
import static com.relicbound.race.ability.Moves.cone;
import static com.relicbound.race.ability.Moves.curse;
import static com.relicbound.race.ability.Moves.cut;
import static com.relicbound.race.ability.Moves.dash;
import static com.relicbound.race.ability.Moves.drain;
import static com.relicbound.race.ability.Moves.dust;
import static com.relicbound.race.ability.Moves.finish;
import static com.relicbound.race.ability.Moves.hunters;
import static com.relicbound.race.ability.Moves.knock;
import static com.relicbound.race.ability.Moves.mend;
import static com.relicbound.race.ability.Moves.noise;
import static com.relicbound.race.ability.Moves.pieces;
import static com.relicbound.race.ability.Moves.power;
import static com.relicbound.race.ability.Moves.self;
import static com.relicbound.race.ability.Moves.wave;

/** What beastfolk can learn in their trees. The numbers are damage and additional damage per level of the power. */
final class BeastPowers {
    private BeastPowers() {
    }

    static void register(Consumer<RacialAbility> register) {
        // --- Beastkin ---
        register.accept(power("rending_claws", 3,
            cone(5.5, 0.6, ParticleTypes.SWEEP_ATTACK, cut(9, 1.6), curse(MobEffects.WITHER, 3, 0)),
            noise(SoundEvents.FOX_BITE, 0.6)));
        register.accept(power("call_of_the_pack", 14,
            hunters(16, 8, dust(0xFFB24A), cut(6, 1.1), curse(MobEffects.SLOWNESS, 1, 1)),
            allies(16, MobEffects.SPEED, 8, 0),
            noise(SoundEvents.WARDEN_ANGRY, 1.6)));
        register.accept(power("primal_rush", 6,
            dash(15, ParticleTypes.CRIT, cut(11, 1.8), curse(MobEffects.SLOWNESS, 2, 2)),
            self(MobEffects.SPEED, 5, 2),
            self(MobEffects.JUMP_BOOST, 5, 1),
            noise(SoundEvents.RAVAGER_STEP, 0.7)));
        register.accept(power("lick_wounds", 15,
            cleanse(),
            mend(1, ParticleTypes.HEART, 10, 1),
            self(MobEffects.REGENERATION, 8, 1),
            noise(SoundEvents.FOX_EAT, 0.8)));
        register.accept(power("apex_predator", 10,
            bolt(14, ParticleTypes.DAMAGE_INDICATOR, finish(20, 3), curse(MobEffects.SLOWNESS, 4, 5), drain(4, 0.4)),
            self(MobEffects.STRENGTH, 6, 1),
            noise(SoundEvents.RAVAGER_ATTACK, 0.6)));
        register.accept(power("spirit_of_the_wild", 42,
            self(MobEffects.STRENGTH, 14, 2),
            self(MobEffects.SPEED, 14, 2),
            self(MobEffects.REGENERATION, 14, 2),
            hunters(18, 12, dust(0xFFD890), cut(12, 2.2), knock(0.3, 0.3)),
            wave(16, pieces(Blocks.DIRT), cut(22, 3.4), knock(0.8, 0.8)),
            noise(SoundEvents.ENDER_DRAGON_GROWL, 1.3)));
    }
}
