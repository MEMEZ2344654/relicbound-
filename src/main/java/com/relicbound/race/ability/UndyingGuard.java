package com.relicbound.race.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/** Lets the undead refuse to die, once per use of their ability. */
public final class UndyingGuard {
    private static final String NAME = "undying_guard";

    private UndyingGuard() {
    }

    static void start(ServerPlayer player, int ticks) {
        LastingEffects.start(player, NAME, ticks, ticks, owner -> {
        });
    }

    /** Returning true cancels the death. */
    public static boolean onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !LastingEffects.isRunning(player, NAME)) {
            return false;
        }
        LastingEffects.stop(player, NAME);
        LastingEffects.stop(player, "refuse_death");
        player.setHealth(player.getMaxHealth() * 0.4F);
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 2));
        player.level().sendParticles(ParticleTypes.SOUL, player.getX(), player.getY(0.5), player.getZ(), 60, 0.4, 0.8, 0.4, 0.08);
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.6F);
        return true;
    }
}
