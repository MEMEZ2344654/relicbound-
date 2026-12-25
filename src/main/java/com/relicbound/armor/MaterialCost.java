package com.relicbound.armor;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

/** An amount of one item that the armor bench takes from the player's inventory. */
public record MaterialCost(Supplier<? extends Item> item, int count) {
    public int countIn(Player player) {
        int found = 0;
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(this.item.get())) {
                found += stack.getCount();
            }
        }
        return found;
    }

    public static boolean canPay(Player player, List<MaterialCost> costs) {
        return player.hasInfiniteMaterials() || costs.stream().allMatch(cost -> cost.countIn(player) >= cost.count);
    }

    /** Takes the items if the player has all of them. Returns whether the price was paid. */
    public static boolean pay(Player player, List<MaterialCost> costs) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }
        if (!canPay(player, costs)) {
            return false;
        }
        for (MaterialCost cost : costs) {
            int remaining = cost.count;
            for (int slot = 0; slot < Inventory.INVENTORY_SIZE && remaining > 0; slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.is(cost.item.get())) {
                    int taken = Math.min(remaining, stack.getCount());
                    stack.shrink(taken);
                    remaining -= taken;
                }
            }
        }
        player.getInventory().setChanged();
        return true;
    }
}
