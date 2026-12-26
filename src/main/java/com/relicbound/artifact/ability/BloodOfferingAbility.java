package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

/** Crimson Chalice: gives up a part of the player's health and turns it into an explosion of blood. */
public final class BloodOfferingAbility extends Ability {
    private static final float OFFERED_SHARE = 0.25F;
    private static final double RADIUS = 6.0;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(0xC01030, 1.6F);

    public BloodOfferingAbility() {
        super("blood_offering", 20);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        float offered = player.getHealth() * OFFERED_SHARE;
        if (player.getHealth() - offered < 1.0F) {
            return false;
        }
        player.setHealth(player.getHealth() - offered);
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 2.5, RADIUS))) {
            if (target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 6.0F + 2.0F * level + offered * 1.5F)) {
                target.knockback(0.6, player.getX() - target.getX(), player.getZ() - target.getZ());
            }
        }
        for (double radius = 1.0; radius <= RADIUS; radius += 1.25) {
            for (int point = 0; point < radius * 7; point++) {
                double angle = Math.PI * 2.0 * point / (radius * 7);
                player.level().sendParticles(BLOOD, player.getX() + Math.cos(angle) * radius, player.getY() + 0.3, player.getZ() + Math.sin(angle) * radius, 1, 0.1, 0.2, 0.1, 0.0);
            }
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.2F, 0.8F);
        player.level().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.2F, 0.6F);
        return true;
    }
}
