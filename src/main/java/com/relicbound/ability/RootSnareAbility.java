package com.relicbound.ability;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Roots break out of the ground in front of the player and hold on to enemies. */
public final class RootSnareAbility extends Ability {
    private static final double RANGE = 9.0;
    private static final double MIN_DOT = 0.6;

    public RootSnareAbility() {
        super("root_snare", 16);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
        List<LivingEntity> targets = targetsAround(player, player.getBoundingBox().inflate(RANGE, 2.0, RANGE)).stream().filter(target -> {
            Vec3 toward = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
            return toward.length() < 2.0 || toward.length() < RANGE && toward.normalize().dot(facing) > MIN_DOT;
        }).toList();
        for (LivingEntity target : targets) {
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 6.0F + 2.0F * level);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50 + 8 * level, 6), player);
        }
        BlockParticleOption roots = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState());
        for (double step = 1.0; step < RANGE; step++) {
            Vec3 point = player.position().add(facing.scale(step));
            player.level().sendParticles(roots, point.x, point.y + 0.3, point.z, 14, step * 0.3, 0.3, step * 0.3, 0.1);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.PLAYERS, 1.8F, 0.6F);
        return true;
    }
}
