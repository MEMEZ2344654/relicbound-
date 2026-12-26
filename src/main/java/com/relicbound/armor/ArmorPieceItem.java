package com.relicbound.armor;

import com.relicbound.client.armor.ArmorClientExtensions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** One wearable piece of an {@link ArmorSet}. */
public final class ArmorPieceItem extends Item {
    private final ArmorSet set;
    private final ArmorType type;

    public ArmorPieceItem(ArmorSet set, ArmorType type, Item.Properties properties) {
        super(properties
            .humanoidArmor(set.material(), type)
            .component(DataComponents.DYED_COLOR, new DyedItemColor(set.defaultMainColor()))
            .component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.DYED_COLOR, true)));
        this.set = set;
        this.type = type;
    }

    public ArmorSet set() {
        return this.set;
    }

    public ArmorType type() {
        return this.type;
    }

    public static ArmorDesign design(ItemStack stack) {
        ArmorDesign design = stack.get(ModDataComponents.ARMOR_DESIGN.get());
        if (design != null) {
            return design;
        }
        return stack.getItem() instanceof ArmorPieceItem piece ? piece.set.defaultDesign() : ArmorSets.RUNESTEEL.defaultDesign();
    }

    /** Mojang marks this method as deprecated, but still uses it for its own items. */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        int level = ArmorUpgrades.level(stack);
        if (level > 0) {
            lines.accept(Component.translatable("tooltip.relicbound.armor_level", level, ArmorUpgrades.MAX_LEVEL).withStyle(ChatFormatting.GOLD));
        }
        if (this.set.requiredLevel() > 1) {
            lines.accept(Component.translatable("tooltip.relicbound.set_level", this.set.requiredLevel()).withStyle(ChatFormatting.GRAY));
        }
        lines.accept(Component.translatable("tooltip.relicbound.set_bonus").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal(" ").append(this.set.bonusDescription()).withStyle(ChatFormatting.DARK_AQUA));
        lines.accept(Component.translatable("tooltip.relicbound.set_ability", Component.keybind("key.relicbound.armor_ability")).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.literal(" ").append(this.set.ability().displayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.accept(Component.literal(" ").append(this.set.ability().description()).withStyle(ChatFormatting.DARK_AQUA));
    }

    /** Only called on clients. */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(ArmorClientExtensions.create());
    }
}
