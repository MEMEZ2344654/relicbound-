package com.relicbound.boss;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/** A ring that runs outward over the floor. Whoever jumps over it is safe. */
final class Shockwave {
    private static final double BLOCKS_PER_TICK = 0.45;
    private static final double JUMP_HEIGHT = 0.45;

    private final Vec3 center;
    private final double maxRadius;
    private final ParticleOptions particle;
    private final Consumer<Player> effect;
    private final Set<UUID> hit = new HashSet<>();
    private double radius = 1.0;

    Shockwave(Vec3 center, double maxRadius, ParticleOptions particle, Consumer<Player> effect) {
        this.center = center;
        this.maxRadius = maxRadius;
        this.particle = particle;
        this.effect = effect;
    }

    /** Returns true once it is over. */
    boolean tick(ServerLevel level) {
        this.radius += BLOCKS_PER_TICK;
        DangerZone.ring(level, this.particle, this.center, this.radius, 0.15);
        for (Player player : level.players()) {
            double distance = player.position().subtract(this.center).horizontalDistance();
            if (DangerZone.isVictim(player) && Math.abs(distance - this.radius) < 0.7 && Math.abs(player.getY() - this.center.y) < JUMP_HEIGHT
                && this.hit.add(player.getUUID())) {
                this.effect.accept(player);
            }
        }
        return this.radius >= this.maxRadius;
    }
}
