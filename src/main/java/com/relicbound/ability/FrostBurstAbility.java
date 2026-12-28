package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Chills enemies around the player, which slows and weakens them. */
public final class FrostBurstAbility extends Ability {
    private static final double RADIUS = 6.0;

    public FrostBurstAbility() {
        super("frost_burst", 20);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 2.0, RADIUS))) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80 + 20 * level, 3), player);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80 + 20 * level, 0), player);
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 2.0F + level);
        }
        player.level().sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY(0.5), player.getZ(), 160, RADIUS / 2, 0.6, RADIUS / 2, 0.05);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }
}
