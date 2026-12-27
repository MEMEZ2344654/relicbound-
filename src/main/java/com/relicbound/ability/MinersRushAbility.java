package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Much faster digging for a few seconds. */
public final class MinersRushAbility extends Ability {
    public MinersRushAbility() {
        super("miners_rush", 45);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        player.addEffect(new MobEffectInstance(MobEffects.HASTE, 200 + 40 * level, 1 + level / 3));
        player.level().sendParticles(ParticleTypes.CRIT, player.getX(), player.getY(0.7), player.getZ(), 30, 0.4, 0.5, 0.4, 0.3);
        player.level().playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.3F);
        return true;
    }
}
