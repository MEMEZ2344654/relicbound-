package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

/** Tidewarden: heals and extinguishes the player and nearby players, and washes enemies away. */
public final class TidalSurgeAbility extends Ability {
    private static final double RADIUS = 6.0;

    public TidalSurgeAbility() {
        super("tidal_surge", 40);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        for (ServerPlayer ally : player.level().getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(RADIUS))) {
            if (ally.isAlive() && !ally.isSpectator() && !isTarget(player, ally)) {
                ally.heal(6.0F + level);
                ally.clearFire();
                splash(ally);
            }
        }
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS))) {
            target.knockback(1.5, player.getX() - target.getX(), player.getZ() - target.getZ());
            target.clearFire();
            splash(target);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.0F, 0.9F);
        return true;
    }

    private static void splash(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SPLASH, entity.getX(), entity.getY(0.6), entity.getZ(), 60, 0.6, 0.6, 0.6, 0.3);
        }
    }
}
