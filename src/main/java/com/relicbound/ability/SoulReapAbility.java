package com.relicbound.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Gravebreaker: drags enemies closer, hurts them and heals the player for each. */
public final class SoulReapAbility extends Ability {
    private static final double RADIUS = 7.0;
    private static final int MAX_HEALED = 5;

    public SoulReapAbility() {
        super("soul_reap", 18);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        List<LivingEntity> targets = targetsAround(player, player.getBoundingBox().inflate(RADIUS, 2.0, RADIUS)).stream().filter(player::hasLineOfSight).toList();
        if (targets.isEmpty()) {
            return false;
        }
        for (LivingEntity target : targets) {
            Vec3 pull = player.position().subtract(target.position());
            if (target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 5.0F + 2.0F * level)) {
                double strength = Math.min(1.1, pull.length() * 0.18) * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                target.setDeltaMovement(pull.normalize().scale(strength).add(0.0, 0.2, 0.0));
                target.hurtMarked = true;
            }
            for (int step = 1; step <= 6; step++) {
                Vec3 point = target.position().add(pull.scale(step / 7.0));
                player.level().sendParticles(ParticleTypes.SOUL, point.x, point.y + 1.0, point.z, 1, 0.05, 0.05, 0.05, 0.01);
            }
        }
        player.heal(Math.min(targets.size(), MAX_HEALED) * (1.5F + 0.25F * level));
        player.level().playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 2.0F, 0.7F);
        return true;
    }
}
