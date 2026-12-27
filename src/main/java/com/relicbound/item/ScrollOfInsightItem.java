package com.relicbound.item;

import com.relicbound.config.ServerConfig;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Gives half a level's worth of progression XP, but high levels are not for sale. */
public final class ScrollOfInsightItem extends HintItem {
    private static final double SHARE_OF_LEVEL = 0.5;
    private static final double MOST_XP = 2000.0;

    public ScrollOfInsightItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            PlayerProgress progress = Progression.get(serverPlayer);
            if (progress.isComplete() || progress.isMaxLevel() && !ServerConfig.PARAGON_LEVELS.get()) {
                player.displayClientMessage(Component.translatable("item.relicbound.scroll_of_insight.nothing"), true);
                return InteractionResult.FAIL;
            }
            Progression.addXp(serverPlayer, Math.min(progress.xpGoal() * SHARE_OF_LEVEL, MOST_XP));
            player.getItemInHand(hand).consume(1, player);
            level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.3F);
            serverPlayer.level().sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY(1.0), player.getZ(), 40, 0.5, 0.6, 0.5, 0.4);
        }
        return InteractionResult.SUCCESS;
    }
}
