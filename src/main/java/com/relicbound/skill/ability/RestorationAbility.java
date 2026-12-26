package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;

/** Arcanist: heals the player and nearby players, and removes harmful effects. */
public final class RestorationAbility extends Ability {
    private static final double RADIUS = 8.0;

    public RestorationAbility() {
        super("restoration", 35);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        for (ServerPlayer ally : player.level().getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(RADIUS))) {
            if (ally.isAlive() && !ally.isSpectator() && !isTarget(player, ally)) {
                ally.heal(6.0F + 1.5F * level);
                List<Holder<MobEffect>> harmful = ally.getActiveEffects().stream().map(MobEffectInstance::getEffect)
                    .filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL).toList();
                harmful.forEach(ally::removeEffect);
                player.level().sendParticles(ParticleTypes.HAPPY_VILLAGER, ally.getX(), ally.getY(0.6), ally.getZ(), 24, 0.5, 0.7, 0.5, 0);
            }
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2F, 1.2F);
        return true;
    }
}
