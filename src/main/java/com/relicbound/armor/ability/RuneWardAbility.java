package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Runesteel: a shield of extra hearts and less damage for ten seconds. */
public final class RuneWardAbility extends Ability {
    private static final int DURATION_TICKS = 200;

    public RuneWardAbility() {
        super("rune_ward", 45);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, DURATION_TICKS, 1 + level / 2));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DURATION_TICKS, 0));
        player.level().sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY(1.0), player.getZ(), 80, 0.6, 0.8, 0.6, 0.6);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.5F);
        return true;
    }
}
