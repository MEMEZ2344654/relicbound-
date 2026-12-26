package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** Arcanist mastery: beams of magic strike the nearest enemies in sight. */
public final class ArcaneStormAbility extends Ability {
    private static final double RANGE = 14.0;

    public ArcaneStormAbility() {
        super("arcane_storm", 30);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        List<LivingEntity> targets = targetsAround(player, player.getBoundingBox().inflate(RANGE)).stream()
            .filter(player::hasLineOfSight)
            .sorted(Comparator.comparingDouble(player::distanceToSqr))
            .limit(4 + level).toList();
        if (targets.isEmpty()) {
            return false;
        }
        Vec3 from = player.getEyePosition().add(0.0, 0.8, 0.0);
        for (LivingEntity target : targets) {
            Vec3 path = target.getBoundingBox().getCenter().subtract(from);
            for (double part = 0.0; part <= 1.0; part += 0.4 / Math.max(path.length(), 0.4)) {
                Vec3 point = from.add(path.scale(part));
                player.level().sendParticles(ParticleTypes.WITCH, point.x, point.y, point.z, 1, 0, 0, 0, 0);
            }
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 8.0F + 2.0F * level);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, 1.1F);
        return true;
    }
}
