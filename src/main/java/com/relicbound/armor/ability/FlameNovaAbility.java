package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

/** Emberforged: a ring of fire that burns enemies and throws them back. It never sets blocks on fire. */
public final class FlameNovaAbility extends Ability {
    private static final double RADIUS = 5.0;

    public FlameNovaAbility() {
        super("flame_nova", 20);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 2.0, RADIUS))) {
            if (target.distanceToSqr(player) <= RADIUS * RADIUS) {
                target.igniteForSeconds(5.0F);
                target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 6.0F + 1.5F * level);
                target.knockback(1.2, player.getX() - target.getX(), player.getZ() - target.getZ());
            }
        }
        for (int step = 0; step < 48; step++) {
            double angle = Math.TAU * step / 48;
            // A count of zero makes the offsets act as a direction, so the flames fly outward.
            player.level().sendParticles(ParticleTypes.FLAME, player.getX(), player.getY(0.3), player.getZ(), 0, Math.cos(angle), 0.05, Math.sin(angle), 0.45);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }
}
