package com.relicbound.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** An item with a line of text that says what it is for. */
public class HintItem extends Item {
    public HintItem(Item.Properties properties) {
        super(properties);
    }

    /** Mojang marks this method as deprecated, but still uses it for its own items. */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable(this.getDescriptionId() + ".hint").withStyle(ChatFormatting.GRAY));
    }
}
