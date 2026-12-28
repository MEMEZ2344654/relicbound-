package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Tears a hole where the player looks. It pulls enemies in and hurts them. */
public final class VoidRendAbility extends Ability {
    private static final double RANGE = 14.0;
    private static final double RADIUS = 6.0;

    public VoidRendAbility() {
        super("void_rend", 20);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 eye = player.getEyePosition();
        Vec3 center = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        for (LivingEntity target : targetsAround(player, AABB.ofSize(center, RADIUS * 2.0, RADIUS * 2.0, RADIUS * 2.0))) {
            Vec3 pull = center.subtract(target.position());
            if (target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 9.0F + 3.0F * level)) {
                double strength = Math.min(1.3, pull.length() * 0.3) * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                target.setDeltaMovement(pull.normalize().scale(strength).add(0.0, 0.15, 0.0));
                target.hurtMarked = true;
            }
        }
        player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z, 260, 0.4, 0.4, 0.4, 0.6);
        player.level().sendParticles(ParticleTypes.SCULK_SOUL, center.x, center.y, center.z, 40, RADIUS / 3, RADIUS / 3, RADIUS / 3, 0.02);
        player.level().playSound(null, center.x, center.y, center.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.3F);
        return true;
    }
}
