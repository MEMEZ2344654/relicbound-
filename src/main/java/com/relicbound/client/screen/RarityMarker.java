package com.relicbound.client.screen;

import com.relicbound.config.ClientConfig;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialItem;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RolledGear;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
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
        if (stack.getItem() instanceof PrimordialItem item && ClientConfig.SLOT_MARKERS.get()) {
            renderFrame(graphics, item.element(), x, y);
        }
        return false;
    }

    /** A light in the colors of the element that runs around the slot. */
    private static void renderFrame(GuiGraphics graphics, PrimordialElement element, int x, int y) {
        int position = (int) (Util.getMillis() / 40L % 60L);
        for (int step = 0; step < 60; step++) {
            int behind = Math.floorMod(position - step, 60);
            int color = ARGB.color(behind < 16 ? 255 - behind * 9 : 105, behind < 5 ? element.lightColor() : element.color());
            int side = step / 15;
            int along = step % 15;
            int left = side == 0 ? along : side == 1 ? 15 : side == 2 ? 15 - along : 0;
            int down = side == 0 ? 0 : side == 1 ? along : side == 2 ? 15 : 15 - along;
            graphics.fill(x + left, y + down, x + left + 1, y + down + 1, color);
        }
    }
}
