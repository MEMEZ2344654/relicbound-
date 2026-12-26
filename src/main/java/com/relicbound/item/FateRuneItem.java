package com.relicbound.item;

import com.relicbound.loot.GearRoller;
import com.relicbound.rarity.Rarity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Gives gear a new random rarity and new affixes. Used in the inventory: pick up the rune and right-click the gear. */
public final class FateRuneItem extends Item {
    public FateRuneItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack rune, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !GearRoller.canRoll(slot.getItem()) || !slot.allowModification(player)) {
            return false;
        }
        boolean clientSide = player.level().isClientSide();
        // The creative inventory only runs on the client. Everywhere else the server rolls and sends the result.
        if (!clientSide || player.isCreative()) {
            ItemStack gear = slot.getItem().copy();
            GearRoller.roll(gear, GearRoller.Source.LOOT, 0.0F, Rarity.UNCOMMON.rank(), RandomSource.create());
            slot.set(gear);
            rune.consume(1, player);
        }
        if (clientSide) {
            player.playSound(SoundEvents.ENCHANTMENT_TABLE_USE, 0.8F, 1.2F);
        }
        return true;
    }

    /** Mojang marks this method as deprecated, but still uses it for its own items. */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.relicbound.fate_rune.hint").withStyle(ChatFormatting.GRAY));
    }
}
