package com.relicbound.soul;

import com.relicbound.item.HintItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Calls the last lost soul of whoever uses it back to them, from any distance and any world. */
public final class SpiritCrystalItem extends HintItem {
    public SpiritCrystalItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer owner) {
            if (!Souls.recall(owner)) {
                owner.displayClientMessage(Component.translatable("gui.relicbound.soul.none").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            player.getItemInHand(hand).consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
