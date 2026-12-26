package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Rides a gust of wind forward, through everyone in the way. */
public final class GaleDashAbility extends Ability {
    private static final double RANGE = 7.0;

    public GaleDashAbility() {
        super("gale_dash", 9);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 look = player.getLookAngle();
        Vec3 direction = new Vec3(look.x, Math.clamp(look.y, -0.3, 0.5), look.z).normalize();
        Vec3 end = player.getEyePosition().add(direction.scale(RANGE));
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().expandTowards(direction.scale(RANGE)).inflate(1.0))) {
            AABB reach = target.getBoundingBox().inflate(1.0);
            // A line that starts inside a box does not count as crossing it.
            boolean inTheWay = reach.contains(player.getEyePosition()) || reach.clip(player.getEyePosition(), end).isPresent();
            if (inTheWay && player.hasLineOfSight(target)) {
                target.hurtServer(player.level(), player.damageSources().playerAttack(player), 6.0F + 2.0F * level);
            }
        }
        player.setDeltaMovement(direction.scale(1.7).add(0.0, 0.15, 0.0));
        player.hurtMarked = true;
        player.resetFallDistance();
        player.level().sendParticles(ParticleTypes.GUST_EMITTER_SMALL, player.getX(), player.getY(0.5), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 1.2F, 1.0F);
        return true;
    }
}
