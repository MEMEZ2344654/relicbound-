package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;

/** Titan's Fist: strikes the ground so hard that everything around is thrown into the air. */
public final class CataclysmAbility extends Ability {
    private static final double RADIUS = 7.0;

    public CataclysmAbility() {
        super("cataclysm", 25);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        if (!player.onGround()) {
            return false;
        }
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 2.0, RADIUS))) {
            if (target.hurtServer(player.level(), player.damageSources().playerAttack(player), 10.0F + 3.0F * level)) {
                target.setDeltaMovement(target.getDeltaMovement().add(0.0, 0.85 * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)), 0.0));
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1), player);
            }
        }
        BlockState ground = player.level().getBlockState(player.getOnPos());
        for (double radius = 1.5; radius <= RADIUS; radius += 1.5) {
            for (int point = 0; point < radius * 6; point++) {
                double angle = Math.PI * 2.0 * point / (radius * 6);
                player.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), player.getX() + Math.cos(angle) * radius, player.getY() + 0.2,
                    player.getZ() + Math.sin(angle) * radius, 4, 0.2, 0.3, 0.2, 0.2);
            }
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.2F, 0.5F);
        return true;
    }
}
