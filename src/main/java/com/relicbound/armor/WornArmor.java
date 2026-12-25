package com.relicbound.armor;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import org.jspecify.annotations.Nullable;

/**
 * A complete set worn by someone.
 *
 * @param level the lowest upgrade level among the four pieces
 */
public record WornArmor(ArmorSet set, int level) {
    /** Returns the worn set, or null unless all four pieces belong to the same one. */
    public static @Nullable WornArmor of(LivingEntity entity) {
        ArmorSet set = null;
        int level = ArmorUpgrades.MAX_LEVEL;
        for (ArmorType type : ArmorSet.PIECES) {
            ItemStack stack = entity.getItemBySlot(type.getSlot());
            if (!(stack.getItem() instanceof ArmorPieceItem piece) || set != null && piece.set() != set) {
                return null;
            }
            set = piece.set();
            level = Math.min(level, ArmorUpgrades.level(stack));
        }
        return new WornArmor(set, level);
    }

    /** The cooldown of a set's ability is stored on its chestplate, so Minecraft syncs and shows it. */
    public static ItemStack cooldownItem(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.CHEST);
    }
}
