package com.relicbound.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Opens the treasure room of a dungeon. Elite mobs carry it. */
public final class VaultKeyItem extends Item {
    public VaultKeyItem(Item.Properties properties) {
        super(properties.stacksTo(16));
    }

    /** Mojang marks this method as deprecated, but still uses it for its own items. */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.relicbound.vault_key.hint").withStyle(ChatFormatting.GRAY));
    }
}
