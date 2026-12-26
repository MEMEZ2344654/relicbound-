package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import com.relicbound.artifact.ArtifactEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.Set;

/** Hourglass of Regret: takes the player back to where they were five seconds ago, with the health they had. */
public final class RewindAbility extends Ability {
    public RewindAbility() {
        super("rewind", 45);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        ArtifactEvents.Moment past = ArtifactEvents.takeMoment(player);
        if (past == null || past.dimension() != player.level().dimension()) {
            return false;
        }
        player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(0.5), player.getZ(), 40, 0.3, 0.6, 0.3, 0.05);
        player.stopRiding();
        player.resetFallDistance();
        player.teleportTo(player.level(), past.position().x, past.position().y, past.position().z, Set.of(), past.yaw(), past.pitch(), true);
        player.setHealth(Math.min(player.getMaxHealth(), Math.max(player.getHealth(), past.health()) + level));
        player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(0.5), player.getZ(), 40, 0.3, 0.6, 0.3, 0.05);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.2F, 1.4F);
        return true;
    }
}
