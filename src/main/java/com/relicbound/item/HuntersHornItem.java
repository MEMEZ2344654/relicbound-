package com.relicbound.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Shows every monster nearby, even through walls, and gives everyone around new strength. */
public final class HuntersHornItem extends HintItem {
    private static final double HUNT_DISTANCE = 40.0;
    private static final double FRIEND_DISTANCE = 16.0;
    private static final int COOLDOWN_TICKS = 1200;
    private static final int GLOW_TICKS = 300;
    private static final int STRENGTH_TICKS = 400;

    public HuntersHornItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            player.getCooldowns().addCooldown(player.getItemInHand(hand), COOLDOWN_TICKS);
            for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(HUNT_DISTANCE), found -> found instanceof Enemy)) {
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS), player);
            }
            for (Player friend : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(FRIEND_DISTANCE))) {
                friend.addEffect(new MobEffectInstance(MobEffects.STRENGTH, STRENGTH_TICKS), player);
                friend.addEffect(new MobEffectInstance(MobEffects.SPEED, STRENGTH_TICKS), player);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 24.0F, 1.2F);
            serverLevel.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY(1.0) + 0.4, player.getZ(), 8, 0.5, 0.2, 0.5, 1.0);
        }
        return InteractionResult.SUCCESS;
    }
}
