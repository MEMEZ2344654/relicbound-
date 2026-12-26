package com.relicbound.client.screen;

import com.relicbound.config.ClientConfig;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RolledGear;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;

/** A small corner in the rarity's color on gear in slots. */
public final class RarityMarker {
    private static final int SIZE = 5;

    private RarityMarker() {
    }

    /** Returns whether it changed how things are drawn, which plain rectangles do not. */
    public static boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        RolledGear gear = Gear.get(stack);
        if (gear != null && ClientConfig.SLOT_MARKERS.get()) {
            int color = ARGB.opaque(gear.rarity().color());
            int shadow = ARGB.opaque(ARGB.scaleRGB(gear.rarity().color(), 0.4F));
            for (int row = 0; row < SIZE; row++) {
                graphics.fill(x, y + row, x + SIZE - row, y + row + 1, color);
                graphics.fill(x + SIZE - row, y + row, x + SIZE - row + 1, y + row + 1, shadow);
            }
        }
        return false;
    }
}
