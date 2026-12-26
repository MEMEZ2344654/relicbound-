package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import com.relicbound.artifact.ArtifactEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Crown of Ash: a cloak of fire that burns everyone who comes close. */
public final class AshenShroudAbility extends Ability {
    private static final double RADIUS = 3.5;

    public AshenShroudAbility() {
        super("ashen_shroud", 32);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        ArtifactEvents.startShroud(player, 120 + 20 * level, level);
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120 + 20 * level, 0, false, false, true));
        player.level().playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.2F, 0.5F);
        return true;
    }

    /** Called every tick while the shroud burns. */
    public static void burn(ServerPlayer player, int level, int time) {
        double angle = time * 0.45;
        for (int flame = 0; flame < 3; flame++) {
            double around = angle + flame * Math.PI * 2.0 / 3.0;
            player.level().sendParticles(ParticleTypes.FLAME, player.getX() + Math.cos(around) * 1.6, player.getY() + 0.3 + (time + flame * 7) % 20 * 0.08,
                player.getZ() + Math.sin(around) * 1.6, 1, 0.05, 0.05, 0.05, 0.005);
        }
        if (time % 10 == 0) {
            for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 1.0, RADIUS))) {
                target.igniteForSeconds(3.0F);
                target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 3.0F + 0.75F * level);
            }
        }
    }
}
