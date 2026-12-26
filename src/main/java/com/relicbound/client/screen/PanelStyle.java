package com.relicbound.client.screen;

import net.minecraft.client.gui.GuiGraphics;

/** The dark panels that the mod's screens are made of. */
final class PanelStyle {
    static final int PANEL = 0xFF2B303C;
    static final int INSET = 0xFF171A22;
    static final int LIGHT = 0xFF5D6A80;
    static final int DARK = 0xFF0E1016;
    static final int TEXT = 0xFFD5DCE8;
    static final int TEXT_DIM = 0xFF8E9AB0;
    static final int HIGHLIGHT = 0xFFB98CFF;
    static final int GOOD = 0xFF8FE08A;
    static final int BAD = 0xFFFF6B6B;

    private PanelStyle() {
    }

    static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        box(graphics, x, y, width, height, PANEL, LIGHT, DARK);
    }

    static void inset(GuiGraphics graphics, int x, int y, int width, int height) {
        box(graphics, x, y, width, height, INSET, DARK, LIGHT);
    }

    static void box(GuiGraphics graphics, int x, int y, int width, int height, int fill, int topLeft, int bottomRight) {
        graphics.fill(x, y, x + width, y + height, bottomRight);
        graphics.fill(x, y, x + width - 1, y + height - 1, topLeft);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, fill);
    }
}
