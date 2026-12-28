package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Warrior: damages enemies around the player and throws them into the air. */
public final class GroundSlamAbility extends Ability {
    private static final double RADIUS = 4.5;

    public GroundSlamAbility() {
        super("ground_slam", 15);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) + 2.0F * level;
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 1.5, RADIUS))) {
            target.hurtServer(player.level(), player.damageSources().playerAttack(player), damage);
            target.push(0.0, 0.55 * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)), 0.0);
            target.hurtMarked = true;
        }
        BlockState ground = player.getBlockStateOn();
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.STONE.defaultBlockState() : ground);
        player.level().sendParticles(dust, player.getX(), player.getY() + 0.1, player.getZ(), 120, RADIUS / 2, 0.1, RADIUS / 2, 0.2);
        player.level().playSound(null, player.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.0F, 0.9F);
        return true;
    }
}
