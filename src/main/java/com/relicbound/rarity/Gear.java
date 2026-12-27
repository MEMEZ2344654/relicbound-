package com.relicbound.rarity;

import com.relicbound.affix.AffixRoll;
import com.relicbound.affix.AttributeAffix;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorUpgrades;
import com.relicbound.armor.ModDataComponents;
import com.relicbound.progression.Progression;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Reads and applies {@link RolledGear}. */
public final class Gear {
    private static final float RELIABLE_DURABILITY = 1.25F;
    private static final List<EquipmentSlot> ARMOR_SLOTS =
        List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private Gear() {
    }

    public static @Nullable RolledGear get(ItemStack stack) {
        return stack.get(ModDataComponents.ROLLED_GEAR.get());
    }

    public static void set(ItemStack stack, Rarity rarity, List<AffixRoll> affixes) {
        stack.set(ModDataComponents.ROLLED_GEAR.get(), new RolledGear(rarity, affixes, stack.getItemHolder(), false));
        recalculate(stack);
    }

    /** Recalculates a stack whose item changed, for example from diamond to netherite. Does nothing otherwise. */
    public static void refresh(ItemStack stack) {
        RolledGear gear = get(stack);
        if (gear != null && !stack.is(gear.item())) {
            set(stack, gear.rarity(), gear.affixes());
        }
    }

    /** Puts gear to sleep if its holder's level is too low, and wakes it up once it is not. Asleep, it is just an ordinary item, except that it stays as durable and as soulbound as before. */
    public static void updateDormant(ItemStack stack, Player holder) {
        RolledGear gear = get(stack);
        if (gear != null) {
            boolean dormant = !Progression.meetsLevel(holder, gear.rarity().requiredLevel());
            if (dormant != gear.dormant()) {
                stack.set(ModDataComponents.ROLLED_GEAR.get(), new RolledGear(gear.rarity(), gear.affixes(), gear.item(), dormant));
                recalculate(stack);
            }
        }
    }

    /**
     * Rebuilds everything that depends on rarity, affixes and armor level from the item's own values. Starting over each
     * time keeps upgrades, rerolls and smithing from piling up on each other.
     */
    public static void recalculate(ItemStack stack) {
        ItemAttributeModifiers attributes = stack.getPrototype().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        if (stack.getItem() instanceof ArmorPieceItem) {
            attributes = ArmorUpgrades.addLevelModifiers(stack, attributes);
        }

        RolledGear gear = get(stack);
        GearCategory category = GearCategory.of(stack);
        if (gear != null && category != null) {
            EquipmentSlotGroup slots = category.slots(stack);
            List<ItemAttributeModifiers.Entry> entries = new ArrayList<>(attributes.modifiers());
            for (AffixRoll roll : gear.affixes()) {
                if (!gear.dormant() && roll.affix() instanceof AttributeAffix affix) {
                    // Hidden, because our own tooltip lists them.
                    entries.add(new ItemAttributeModifiers.Entry(
                        affix.attribute(), affix.modifier(roll.value(), slots), slots, ItemAttributeModifiers.Display.hidden()));
                }
            }
            attributes = new ItemAttributeModifiers(entries);

            reset(stack, DataComponents.MAX_DAMAGE);
            reset(stack, DataComponents.UNBREAKABLE);
            if (gear.rarity() == Rarity.COMMON && stack.isDamageableItem()) {
                stack.set(DataComponents.MAX_DAMAGE, Math.round(stack.getMaxDamage() * RELIABLE_DURABILITY));
            } else if (gear.rarity() == Rarity.LEGENDARY) {
                stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
            }
            stack.set(DataComponents.ITEM_NAME, stack.getPrototype().getOrDefault(DataComponents.ITEM_NAME, stack.getItemName())
                .copy().withColor(gear.rarity().color()));
            stack.set(DataComponents.TOOLTIP_STYLE, gear.rarity().tooltipStyle());
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes);
    }

    /** Puts a component back to what the item has by default. */
    private static <T> void reset(ItemStack stack, DataComponentType<T> type) {
        stack.set(type, stack.getPrototype().get(type));
    }

    /**
     * The rolls that count for someone right now: worn armor plus one held item.
     *
     * @param held the item to count as held. For an arrow this is the bow that shot it.
     */
    public static List<RolledGear> active(LivingEntity entity, @Nullable ItemStack held) {
        List<RolledGear> active = new ArrayList<>(5);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            RolledGear gear = get(stack);
            if (gear != null && !gear.dormant() && GearCategory.of(stack) == GearCategory.ARMOR) {
                active.add(gear);
            }
        }
        if (held != null) {
            RolledGear gear = get(held);
            if (gear != null && !gear.dormant() && GearCategory.of(held) != GearCategory.ARMOR) {
                active.add(gear);
            }
        }
        return active;
    }
}
