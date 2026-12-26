package com.relicbound.ability;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Hollow Scepter: a ray that goes through every enemy in its way, but not through walls. */
public final class ArcaneLanceAbility extends Ability {
    private static final double RANGE = 24.0;
    private static final DustParticleOptions RAY = new DustParticleOptions(0xB98CFF, 1.3F);

    public ArcaneLanceAbility() {
        super("arcane_lance", 9);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 eyes = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = player.level().clip(new ClipContext(eyes, eyes.add(look.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        for (LivingEntity target : targetsAround(player, new AABB(eyes, end).inflate(1.0))) {
            if (target.getBoundingBox().inflate(0.4).clip(eyes, end).isPresent() || target.getBoundingBox().contains(eyes)) {
                target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 8.0F + 3.0F * level);
                player.level().sendParticles(ParticleTypes.WITCH, target.getX(), target.getY(0.5), target.getZ(), 12, 0.3, 0.4, 0.3, 0.1);
            }
        }
        double length = eyes.distanceTo(end);
        for (double distance = 1.0; distance < length; distance += 0.3) {
            Vec3 point = eyes.add(look.scale(distance)).subtract(0.0, 0.25, 0.0);
            player.level().sendParticles(RAY, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, 1.5F);
        return true;
    }
}
