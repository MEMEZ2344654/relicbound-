package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Warrior mastery: strength, resistance and speed at once. */
public final class WarlordsFuryAbility extends Ability {
    public WarlordsFuryAbility() {
        super("warlords_fury", 60);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        int duration = 200 + 20 * level;
        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, 1));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, duration, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 0));
        player.level().sendParticles(ParticleTypes.LAVA, player.getX(), player.getY(0.4), player.getZ(), 24, 0.5, 0.4, 0.5, 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.5F, 1.4F);
        return true;
    }
}
