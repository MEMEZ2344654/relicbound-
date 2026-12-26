package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import com.relicbound.artifact.ArtifactEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/** Stormheart Idol: lightning jumps from enemy to enemy. */
public final class StormSurgeAbility extends Ability {
    private static final double FIRST_RANGE = 12.0;
    private static final double JUMP_RANGE = 7.0;

    public StormSurgeAbility() {
        super("storm_surge", 16);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 from = player.getEyePosition();
        Set<LivingEntity> hit = new HashSet<>();
        for (int jump = 0; jump < 4 + level; jump++) {
            Vec3 start = from;
            double range = jump == 0 ? FIRST_RANGE : JUMP_RANGE;
            LivingEntity next = targetsAround(player, new AABB(start, start).inflate(range)).stream()
                .filter(target -> !hit.contains(target) && target.getBoundingBox().getCenter().closerThan(start, range))
                .min(Comparator.comparingDouble(target -> target.distanceToSqr(start))).orElse(null);
            if (next == null) {
                break;
            }
            hit.add(next);
            Vec3 center = next.getBoundingBox().getCenter();
            ArtifactEvents.drawLightning(player.level(), start, center);
            next.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 8.0F + 2.0F * level);
            from = center;
        }
        if (hit.isEmpty()) {
            return false;
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.2F, 1.5F);
        return true;
    }
}
