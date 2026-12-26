package com.relicbound.affix;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** One attack, as seen by affixes. The attacker is null for damage without one, such as falling. */
public record Hit(ServerLevel level, @Nullable LivingEntity attacker, LivingEntity target, DamageSource source) {
    public static float healthShare(LivingEntity entity) {
        return entity.getHealth() / entity.getMaxHealth();
    }
}
