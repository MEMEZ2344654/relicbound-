package com.relicbound.client.screen;

import com.relicbound.affix.Affix;
import com.relicbound.affix.AffixRoll;
import com.relicbound.client.ModKeys;
import com.relicbound.progression.Progression;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.Rarity;
import com.relicbound.rarity.RolledGear;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Adds rarity, trait and affixes to the tooltip of rolled gear. The frame around it comes from the item's tooltip style. */
public final class RarityTooltip {
    private RarityTooltip() {
    }

    public static void add(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        RolledGear gear = Gear.get(stack);
        List<Component> tooltip = event.getToolTip();
        if (gear == null || tooltip.isEmpty()) {
            return;
        }
        Rarity rarity = gear.rarity();
        if (rarity.rank() >= Rarity.EPIC.rank() && !stack.has(DataComponents.CUSTOM_NAME)) {
            tooltip.set(0, shimmer(stack.getHoverName().getString(), rarity.color()));
        }

        List<Component> lines = new ArrayList<>();
        lines.add(rarity.displayName().withStyle(ChatFormatting.BOLD));
        lines.add(rarity.traitDescription().copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        int level = rarity.requiredLevel();
        if (level > 1) {
            boolean allowed = event.getEntity() == null || Progression.meetsLevel(event.getEntity(), level);
            lines.add(allowed ? Component.translatable("tooltip.relicbound.requires_level", level).withStyle(ChatFormatting.DARK_GRAY)
                : Component.translatable("tooltip.relicbound.dormant", level).withStyle(ChatFormatting.RED));
        }
        boolean details = Minecraft.getInstance().hasShiftDown();
        gear.affixes().stream()
            .filter(roll -> roll.affix() != null)
            .sorted(Comparator.comparing(roll -> roll.affix().type()))
            .forEach(roll -> lines.add(describe(roll, rarity, details)));
        if (!details && gear.affixes().stream().anyMatch(roll -> roll.affix() != null && roll.affix().hasValue())) {
            lines.add(Component.translatable("tooltip.relicbound.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.addAll(1, lines);
    }

    private static Component describe(AffixRoll roll, Rarity rarity, boolean details) {
        Affix affix = roll.affix();
        MutableComponent line = Component.literal("◆ ").append(affix.describe(roll.value())).withStyle(affix.type().color());
        if (affix.type() == Affix.Type.ABILITY) {
            line.append(Component.literal(" [").append(ModKeys.ITEM_ABILITY.getTranslatedKeyMessage()).append("]").withStyle(ChatFormatting.GRAY));
        }
        if (details && affix.hasValue()) {
            line.append(Component.literal(" (" + affix.format(affix.valueAt(0.0F, rarity.power())) + " - "
                + affix.format(affix.valueAt(1.0F, rarity.power())) + ")").withStyle(ChatFormatting.DARK_GRAY));
        }
        return line;
    }

    /** Colors each letter so that a band of light moves across the name. */
    private static Component shimmer(String text, int color) {
        MutableComponent name = Component.empty();
        float time = Util.getMillis() / 1600.0F;
        for (int index = 0; index < text.length(); index++) {
            float wave = Mth.sin((time - index / 14.0F) * Mth.TWO_PI);
            float light = Math.max(0.0F, wave) * 0.75F;
            name.append(Component.literal(String.valueOf(text.charAt(index)))
                .withColor(ARGB.srgbLerp(light, ARGB.opaque(color), 0xFFFFFFFF) & 0xFFFFFF));
        }
        return name;
    }
}
