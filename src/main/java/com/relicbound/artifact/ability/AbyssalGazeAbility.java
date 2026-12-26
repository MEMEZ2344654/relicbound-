package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Eye of the Abyss: everything the player looks at freezes in fear. */
public final class AbyssalGazeAbility extends Ability {
    private static final double RANGE = 13.0;
    private static final double MIN_DOT = 0.65;

    public AbyssalGazeAbility() {
        super("abyssal_gaze", 24);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 look = player.getLookAngle();
        List<LivingEntity> targets = targetsAround(player, player.getBoundingBox().inflate(RANGE)).stream()
            .filter(target -> target.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize().dot(look) > MIN_DOT && player.hasLineOfSight(target)).toList();
        if (targets.isEmpty()) {
            return false;
        }
        int ticks = 60 + 12 * level;
        for (LivingEntity target : targets) {
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 4.0F + level);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ticks, 5), player);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 1), player);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks), player);
            player.level().sendParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getY(0.6), target.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.PLAYERS, 1.2F, 1.4F);
        return true;
    }
}
