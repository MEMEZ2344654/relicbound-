package com.relicbound.item;

import com.relicbound.dungeon.DungeonManager;
import com.relicbound.quest.Quests;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Set;

/** Takes its owner back to the last village they visited. Ringing it takes a moment, and being moved does not stop it. */
public final class HomewardBellItem extends HintItem {
    private static final int RING_TICKS = 60;
    private static final int COOLDOWN_TICKS = 20 * 60 * 8;

    public HomewardBellItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            Component problem = DungeonManager.isDungeon(level) ? Component.translatable("item.relicbound.homeward_bell.dungeon")
                : Quests.get(serverPlayer).village().isEmpty() ? Component.translatable("item.relicbound.homeward_bell.nowhere") : null;
            if (problem != null) {
                player.displayClientMessage(problem.copy().withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5F, 0.8F);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, user.getX(), user.getY(0.5), user.getZ(), 6, 0.3, 0.6, 0.3, 0.4);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof ServerPlayer player && !DungeonManager.isDungeon(level)) {
            GlobalPos village = Quests.get(player).village().orElse(null);
            ServerLevel target = village == null ? null : player.level().getServer().getLevel(village.dimension());
            if (target != null) {
                BlockPos bell = village.pos().offset(2, 0, 0);
                target.getChunk(bell);
                int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bell.getX(), bell.getZ());
                player.stopRiding();
                player.resetFallDistance();
                player.teleportTo(target, bell.getX() + 0.5, y, bell.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true);
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                target.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.5F, 1.0F);
                target.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(0.5), player.getZ(), 40, 0.3, 0.6, 0.3, 0.05);
            }
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return RING_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }
}
