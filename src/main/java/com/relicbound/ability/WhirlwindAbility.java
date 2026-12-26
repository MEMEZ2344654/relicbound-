package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Hits every enemy around the player with most of the weapon's damage. */
public final class WhirlwindAbility extends Ability {
    private static final double RADIUS = 3.5;

    public WhirlwindAbility() {
        super("whirlwind", 12);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.7F + 0.08F * level);
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 1.0, RADIUS))) {
            target.hurtServer(player.level(), player.damageSources().playerAttack(player), damage);
            target.knockback(0.5, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
        for (int step = 0; step < 8; step++) {
            double angle = Math.TAU * step / 8;
            player.level().sendParticles(ParticleTypes.SWEEP_ATTACK,
                player.getX() + Math.cos(angle) * 2.0, player.getY(0.5), player.getZ() + Math.sin(angle) * 2.0, 1, 0, 0, 0, 0);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }
}
