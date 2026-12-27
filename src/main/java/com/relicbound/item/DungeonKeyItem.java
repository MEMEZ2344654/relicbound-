package com.relicbound.item;

import com.relicbound.dungeon.DungeonDifficulty;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Opens one dungeon of a certain difficulty at a dungeon gate. */
public final class DungeonKeyItem extends Item {
    private final DungeonDifficulty difficulty;

    public DungeonKeyItem(DungeonDifficulty difficulty, Item.Properties properties) {
        super(properties.stacksTo(16));
        this.difficulty = difficulty;
    }

    /** Mojang marks this method as deprecated, but still uses it for its own items. */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.relicbound.dungeon_key.hint", this.difficulty.displayName()).withStyle(ChatFormatting.GRAY));
    }
}
