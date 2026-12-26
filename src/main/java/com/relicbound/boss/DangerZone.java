package com.relicbound.boss;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/** A circle on the floor that warns first and hurts everyone in it a moment later. */
final class DangerZone {
    private static final double HEIGHT = 2.5;

    private final Vec3 center;
    private final double radius;
    private final int warningTicks;
    private final ParticleOptions warning;
    private final ParticleOptions burst;
    private final SoundEvent sound;
    private final Consumer<Player> effect;
    private int ticks;

    DangerZone(Vec3 center, double radius, int warningTicks, int color, ParticleOptions burst, SoundEvent sound, Consumer<Player> effect) {
        this.center = center;
        this.radius = radius;
        this.warningTicks = warningTicks;
        this.warning = new DustParticleOptions(color, 1.3F);
        this.burst = burst;
        this.sound = sound;
        this.effect = effect;
    }

    /** Returns true once it is over. */
    boolean tick(ServerLevel level) {
        if (this.ticks++ < this.warningTicks) {
            if (this.ticks % 3 == 1) {
                ring(level, this.warning, this.center, this.radius, 0.1);
                // An inner ring that closes in shows how much time is left.
                ring(level, this.warning, this.center, this.radius * (1.0 - (double) this.ticks / this.warningTicks), 0.1);
            }
            return false;
        }
        int count = (int) (18 * this.radius);
        level.sendParticles(this.burst, this.center.x, this.center.y + 0.3, this.center.z, count, this.radius / 2.2, 0.5, this.radius / 2.2, 0.08);
        level.playSound(null, this.center.x, this.center.y, this.center.z, this.sound, SoundSource.HOSTILE, 0.8F, 0.9F + level.getRandom().nextFloat() * 0.2F);
        for (Player player : level.players()) {
            if (isVictim(player) && player.position().subtract(this.center).horizontalDistance() < this.radius + 0.2
                && player.getY() > this.center.y - 1.0 && player.getY() < this.center.y + HEIGHT) {
                this.effect.accept(player);
            }
        }
        return true;
    }

    static boolean isVictim(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    static void ring(ServerLevel level, ParticleOptions particle, Vec3 center, double radius, double height) {
        int points = Math.max(6, (int) (radius * 9.0));
        for (int point = 0; point < points; point++) {
            double angle = Math.PI * 2.0 * point / points;
            level.sendParticles(particle, center.x + Math.cos(angle) * radius, center.y + height, center.z + Math.sin(angle) * radius, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }
}
