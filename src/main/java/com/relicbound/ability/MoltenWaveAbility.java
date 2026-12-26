package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Cindermaul: a wave of fire rolls forward and burns everything in front of the player. */
public final class MoltenWaveAbility extends Ability {
    private static final double RANGE = 9.0;
    private static final double MIN_DOT = 0.75;

    public MoltenWaveAbility() {
        super("molten_wave", 16);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RANGE, 2.0, RANGE))) {
            Vec3 toward = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
            boolean inFront = toward.length() < 1.5 || toward.normalize().dot(facing) > MIN_DOT;
            if (inFront && toward.length() < RANGE + target.getBbWidth() / 2.0 && player.hasLineOfSight(target)
                && target.hurtServer(player.level(), player.damageSources().playerAttack(player), 9.0F + 3.0F * level)) {
                target.igniteForSeconds(4.0F + level);
                target.knockback(0.8, -facing.x, -facing.z);
            }
        }
        for (int step = 1; step <= 9; step++) {
            for (int across = -step; across <= step; across += 2) {
                Vec3 point = player.position().add(facing.scale(step)).add(facing.yRot((float) (Math.PI / 2.0)).scale(across * 0.4));
                player.level().sendParticles(ParticleTypes.FLAME, point.x, point.y + 0.3, point.z, 4, 0.2, 0.25, 0.2, 0.03);
            }
        }
        player.level().sendParticles(ParticleTypes.LAVA, player.getX() + facing.x * 3.0, player.getY() + 0.5, player.getZ() + facing.z * 3.0, 20, 1.5, 0.2, 1.5, 0.0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.0F, 0.7F);
        player.level().playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }
}
