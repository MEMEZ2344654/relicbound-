package com.relicbound.item;

import com.relicbound.dungeon.DungeonManager;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import com.relicbound.village.Settlement;
import com.relicbound.village.SettlementManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

/** Used on a bell, it starts a village there. */
public final class SettlementCharterItem extends HintItem {
    private static final int FOUNDER_REPUTATION = 40;

    public SettlementCharterItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Comes before the bell itself, which would only ring. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.BELL)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level && context.getPlayer() instanceof ServerPlayer player) {
            Settlement village = DungeonManager.isDungeon(level) ? null : SettlementManager.get(level).found(level, context.getClickedPos());
            if (village == null) {
                player.displayClientMessage(Component.translatable("item.relicbound.settlement_charter.taken").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            stack.consume(1, player);
            village.addReputation(player, FOUNDER_REPUTATION);
            Progression.award(player, "progression/founder");
            player.sendSystemMessage(Component.translatable("item.relicbound.settlement_charter.founded", village.name()).withStyle(ChatFormatting.GOLD));
            level.playSound(null, context.getClickedPos(), ModSounds.VILLAGE_GROWS.get(), SoundSource.NEUTRAL, 2.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }
}
