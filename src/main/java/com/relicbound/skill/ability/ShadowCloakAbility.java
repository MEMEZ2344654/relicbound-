package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;

/** Ranger mastery: turns invisible, runs faster and makes mobs lose track of the player. */
public final class ShadowCloakAbility extends Ability {
    private static final double RANGE = 24.0;

    public ShadowCloakAbility() {
        super("shadow_cloak", 45);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        int duration = 160 + 20 * level;
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, duration, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 1, false, false, true));
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(RANGE), mob -> mob.getTarget() == player)) {
            mob.setTarget(null);
        }
        player.level().sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY(0.5), player.getZ(), 50, 0.4, 0.8, 0.4, 0.02);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.PLAYERS, 0.8F, 1.2F);
        return true;
    }
}
