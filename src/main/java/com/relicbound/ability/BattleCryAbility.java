package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Strength and speed for a few seconds. */
public final class BattleCryAbility extends Ability {
    public BattleCryAbility() {
        super("battle_cry", 40);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        int duration = 160 + 20 * level;
        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, level >= 4 ? 1 : 0));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 0));
        player.level().sendParticles(ParticleTypes.ANGRY_VILLAGER, player.getX(), player.getY(1.0), player.getZ(), 8, 0.5, 0.3, 0.5, 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.7F, 1.4F);
        return true;
    }
}
