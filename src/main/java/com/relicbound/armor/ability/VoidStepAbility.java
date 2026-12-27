package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/** Voidwalker: a short teleport in the direction the player looks. It never passes through walls. */
public final class VoidStepAbility extends Ability {
    private static final double STEP = 0.5;

    public VoidStepAbility() {
        super("void_step", 8);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 look = player.getLookAngle();
        Vec3 eyes = player.getEyePosition();
        double range = 10.0 + 2.0 * level;
        double clear = player.level()
            .clip(new ClipContext(eyes, eyes.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
            .getLocation().distanceTo(eyes);

        // Walk back from the farthest point until the whole body fits.
        for (double distance = clear; distance >= 1.0; distance -= STEP) {
            Vec3 offset = look.scale(distance);
            if (player.level().getWorldBorder().isWithinBounds(player.position().add(offset))
                && player.level().noCollision(player, player.getBoundingBox().move(offset))) {
                burst(player);
                player.stopRiding();
                player.teleportTo(player.getX() + offset.x, player.getY() + offset.y, player.getZ() + offset.z);
                player.resetFallDistance();
                burst(player);
                return true;
            }
        }
        return false;
    }

    private static void burst(ServerPlayer player) {
        player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(0.5), player.getZ(), 40, 0.3, 0.7, 0.3, 0.08);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.2F);
    }
}
