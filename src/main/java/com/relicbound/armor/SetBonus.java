package com.relicbound.armor;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;

/** Behavior that is active while a player wears a whole armor set. Runs on the server only. */
public interface SetBonus {
    SetBonus NONE = new SetBonus() {
    };

    /** Called once per second. */
    default void tick(ServerPlayer player) {
    }

    /** Return true to ignore the attack completely. */
    default boolean ignoresDamage(ServerPlayer player, DamageSource source) {
        return false;
    }

    /** Called when the wearer is about to take damage. */
    default void onHurt(ServerPlayer player, DamageSource source) {
    }

    /** Keeps status effects running without particles. They end shortly after the armor is taken off. */
    static SetBonus effects(List<Holder<MobEffect>> effects) {
        return new SetBonus() {
            @Override
            public void tick(ServerPlayer player) {
                giveEffects(player, effects);
            }
        };
    }

    static void giveEffects(ServerPlayer player, List<Holder<MobEffect>> effects) {
        // Night vision flickers below ten seconds, so effects are kept a little above that.
        effects.forEach(effect -> player.addEffect(new MobEffectInstance(effect, 260, 0, true, false, true)));
    }
}
