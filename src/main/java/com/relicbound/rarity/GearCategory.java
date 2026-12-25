package com.relicbound.rarity;

import com.relicbound.Relicbound;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

/** Kinds of gear that can have a rarity. Item tags decide what belongs where, so data packs and other mods can add to them. */
public enum GearCategory {
    MELEE("melee"),
    RANGED("ranged"),
    ARMOR("armor"),
    TOOL("tools");

    private final TagKey<Item> tag;

    GearCategory(String tag) {
        this.tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "gear/" + tag));
    }

    /** Returns null for items that never have a rarity. Axes count as weapons, because the weapon tag is checked first. */
    public static @Nullable GearCategory of(ItemStack stack) {
        for (GearCategory category : values()) {
            if (stack.is(category.tag)) {
                return category;
            }
        }
        return null;
    }

    /** Where the item has to be for its attributes to count. */
    public EquipmentSlotGroup slots(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return this == ARMOR && equippable != null ? EquipmentSlotGroup.bySlot(equippable.slot()) : EquipmentSlotGroup.MAINHAND;
    }
}
