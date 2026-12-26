package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Darkness falls on everyone but the player, who grows stronger in it. */
public final class EclipseAbility extends Ability {
    private static final double RADIUS = 11.0;
    private static final int DURATION_TICKS = 160;

    public EclipseAbility() {
        super("eclipse", 60);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        int duration = DURATION_TICKS + 20 * level;
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 4.0, RADIUS))) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 1), player);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, 1), player);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, duration, 0), player);
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 6.0F + 2.0F * level);
        }
        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, 1));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, duration, 0));
        player.level().sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY(0.5), player.getZ(), 200, RADIUS / 2, 1.0, RADIUS / 2, 0.02);
        player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(0.5), player.getZ(), 160, 1.0, 1.2, 1.0, 0.5);
        player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1.2F, 0.6F);
        return true;
    }
}
