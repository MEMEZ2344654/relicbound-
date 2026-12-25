package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Throws the player forward. */
public final class LungeAbility extends Ability {
    public LungeAbility() {
        super("lunge", 6);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 look = player.getLookAngle();
        double strength = 1.1 + 0.12 * level;
        player.setDeltaMovement(look.x * strength, Math.clamp(look.y * strength, 0.15, 0.7), look.z * strength);
        // Players control their own movement, so the client has to be told about the push.
        player.hurtMarked = true;
        player.resetFallDistance();
        player.level().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(0.2), player.getZ(), 14, 0.3, 0.1, 0.3, 0.05);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.8F, 1.2F);
        return true;
    }
}
