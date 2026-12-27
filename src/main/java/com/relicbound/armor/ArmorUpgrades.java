package com.relicbound.armor;

import com.relicbound.Relicbound;
import com.relicbound.item.ModItems;
import com.relicbound.rarity.Gear;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;

/** Upgrade levels of armor pieces: what they give and what they cost. */
public final class ArmorUpgrades {
    public static final int MAX_LEVEL = 5;
    private static final double ARMOR_PER_LEVEL = 0.2;
    private static final double TOUGHNESS_PER_LEVEL = 0.3;

    private ArmorUpgrades() {
    }

    public static int level(ItemStack stack) {
        return Math.min(stack.getOrDefault(ModDataComponents.ARMOR_LEVEL.get(), 0), MAX_LEVEL);
    }

    /** Raises one piece by one level. Enchantments, damage, design and rarity are kept. */
    public static void levelUp(ItemStack stack) {
        if (stack.getItem() instanceof ArmorPieceItem && level(stack) < MAX_LEVEL) {
            stack.set(ModDataComponents.ARMOR_LEVEL.get(), level(stack) + 1);
            Gear.recalculate(stack);
        }
    }

    /** Adds what the piece's level gives to the attributes it has by default. */
    public static ItemAttributeModifiers addLevelModifiers(ItemStack stack, ItemAttributeModifiers attributes) {
        int level = level(stack);
        if (level == 0 || !(stack.getItem() instanceof ArmorPieceItem piece)) {
            return attributes;
        }
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(piece.type().getSlot());
        Identifier id = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "armor_level." + piece.type().getName());
        return attributes
            .withModifierAdded(Attributes.ARMOR, new AttributeModifier(id, ARMOR_PER_LEVEL * level, AttributeModifier.Operation.ADD_VALUE), slot)
            .withModifierAdded(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, TOUGHNESS_PER_LEVEL * level, AttributeModifier.Operation.ADD_VALUE), slot);
    }

    /** The pieces an upgrade would raise: those that share the lowest level, so sets catch up before moving on. */
    public static List<ItemStack> piecesToUpgrade(List<ItemStack> pieces) {
        int lowest = pieces.stream().mapToInt(ArmorUpgrades::level).min().orElse(MAX_LEVEL);
        return lowest >= MAX_LEVEL ? List.of() : pieces.stream().filter(piece -> level(piece) == lowest).toList();
    }

    /** Price for raising the given pieces, which must share a set and a level. */
    public static List<MaterialCost> cost(List<ItemStack> pieces) {
        if (pieces.isEmpty() || !(pieces.getFirst().getItem() instanceof ArmorPieceItem piece)) {
            return List.of();
        }
        int level = level(pieces.getFirst());
        return List.of(
            new MaterialCost(piece.set().core(), pieces.size() * (1 + level / 2)),
            new MaterialCost(() -> ModItems.RUNESTEEL_INGOT.get(), pieces.size() * (1 + level))
        );
    }
}
