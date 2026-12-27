package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Heals the player and everyone at their side, while vines hold on to enemies. */
public final class OvergrowthAbility extends Ability {
    private static final double RADIUS = 8.0;

    public OvergrowthAbility() {
        super("overgrowth", 50);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        for (Player ally : player.level().getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(RADIUS), Player::isAlive)) {
            if (ally == player || ally.isAlliedTo(player) || !player.canHarmPlayer(ally)) {
                ally.heal(6.0F + 1.5F * level);
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1), player);
            }
        }
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 3.0, RADIUS))) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60 + 10 * level, 5), player);
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), 4.0F + 2.0F * level);
        }
        player.level().sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(0.4), player.getZ(), 120, RADIUS / 2, 0.8, RADIUS / 2, 0.0);
        player.level().sendParticles(ParticleTypes.WARPED_SPORE, player.getX(), player.getY(1.0), player.getZ(), 150, RADIUS / 2, 1.2, RADIUS / 2, 0.0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.PLAYERS, 2.0F, 0.6F);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.7F, 1.5F);
        return true;
    }
}
