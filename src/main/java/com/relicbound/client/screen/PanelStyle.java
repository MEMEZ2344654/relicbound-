package com.relicbound.client.screen;

import com.relicbound.Relicbound;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/**
 * What all of the mod's screens and overlays are made of: gold frames around dark stone. The pictures are in
 * {@code textures/gui/sprites/ui}, so resource packs can replace them. Grey ones get their color here.
 */
final class PanelStyle {
    static final int TITLE = 0xFFF2D28C;
    static final int TEXT = 0xFFEAE3D6;
    static final int TEXT_DIM = 0xFFA79DB8;
    static final int HIGHLIGHT = 0xFFC9A6FF;
    static final int GOLD = 0xFFFFC95C;
    static final int GOOD = 0xFF93E58C;
    static final int BAD = 0xFFFF7A74;
    /** For everything that is out of reach. */
    static final int LOCKED = 0xFF5A5168;
    static final int DARK = 0xFF100D17;
    /** Laid over what cannot be used. */
    static final int VEIL = 0xA8130F1C;

    static final int HEADER_HEIGHT = 16;
    private static final int FRAME = 5;
    private static final int SHADOW = 14;

    private PanelStyle() {
    }

    private static Identifier sprite(String name) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "ui/" + name);
    }

    static void draw(GuiGraphics graphics, String name, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite(name), x, y, width, height);
    }

    static void draw(GuiGraphics graphics, String name, int x, int y, int width, int height, int color) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite(name), x, y, width, height, color);
    }

    // --- Panels ----------------------------------------------------------------------------------------------------

    /** The whole screen. The frame lies around the given area, so nothing inside has to make room for it. */
    static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        draw(graphics, "shadow", x - SHADOW, y - SHADOW + 3, width + 2 * SHADOW, height + 2 * SHADOW);
        draw(graphics, "panel", x - FRAME, y - FRAME, width + 2 * FRAME, height + 2 * FRAME);
    }

    /** The band with the title at the top of a panel. */
    static void header(GuiGraphics graphics, int x, int y, int width) {
        draw(graphics, "header", x, y, width, HEADER_HEIGHT);
        draw(graphics, "gem", x + width / 2 - 4, y + 11, 9, 7);
    }

    static void title(GuiGraphics graphics, Font font, Component text, int x, int y) {
        graphics.drawString(font, text, x, y, TITLE, true);
    }

    static void inset(GuiGraphics graphics, int x, int y, int width, int height) {
        draw(graphics, "inset", x, y, width, height);
    }

    /** A place for a person: light in their color, and a ring under their feet. */
    static void stage(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        inset(graphics, x, y, width, height);
        graphics.fillGradient(x + 2, y + height / 3, x + width - 2, y + height - 2, ARGB.color(0, color), ARGB.color(95, color));
        int ground = Math.min(56, width - 8);
        draw(graphics, "ground", x + (width - ground) / 2, y + height - 22, ground, 18, ARGB.opaque(color));
    }

    // --- Parts -----------------------------------------------------------------------------------------------------

    /** An entry of a list. The chosen one gets a frame in its color. */
    static void row(GuiGraphics graphics, int x, int y, int width, int height, boolean chosen, boolean hovered, int color) {
        draw(graphics, chosen ? "row_selected" : hovered ? "row_hover" : "row", x, y, width, height);
        if (chosen) {
            graphics.fillGradient(x + 1, y + height / 2, x + width - 1, y + height - 1, ARGB.color(0, color), ARGB.color(70, color));
            frame(graphics, x, y, width, height, color);
        }
    }

    static void frame(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        draw(graphics, "row_frame", x, y, width, height, ARGB.opaque(color));
    }

    /** Around an item at the given place. */
    static void slot(GuiGraphics graphics, int x, int y) {
        draw(graphics, "slot", x - 1, y - 1, 18, 18);
    }

    /** A precious slot, around an item at the given place. */
    static void socket(GuiGraphics graphics, int x, int y, int color) {
        draw(graphics, "socket", x - 6, y - 6, 28, 28, ARGB.opaque(color));
    }

    /** A bar with a frame of one pixel inside the given area. */
    static void bar(GuiGraphics graphics, int x, int y, int width, int height, float share, int color) {
        draw(graphics, "bar", x, y, width, height);
        fill(graphics, x + 1, y + 1, width - 2, height - 2, share, color);
    }

    /** A bar with a golden frame of three pixels. */
    static void goldBar(GuiGraphics graphics, int x, int y, int width, int height, float share, int color) {
        draw(graphics, "bar_gold", x, y, width, height);
        fill(graphics, x + 3, y + 3, width - 6, height - 6, share, color);
    }

    /** What is in a bar: rounded by light and shadow, with a bright tip and a gleam that passes over it from time to time. */
    static void fill(GuiGraphics graphics, int x, int y, int width, int height, float share, int color) {
        int filled = Math.round(width * Mth.clamp(share, 0.0F, 1.0F));
        if (filled <= 0) {
            return;
        }
        graphics.fillGradient(x, y, x + filled, y + height, ARGB.opaque(ARGB.scaleRGB(color, 1.35F)), ARGB.opaque(ARGB.scaleRGB(color, 0.75F)));
        if (height > 2) {
            graphics.fill(x, y, x + filled, y + 1, ARGB.opaque(ARGB.srgbLerp(0.45F, ARGB.opaque(color), 0xFFFFFFFF)));
        }
        if (filled < width) {
            graphics.fill(x + filled - 1, y, x + filled, y + height, ARGB.opaque(ARGB.srgbLerp(0.6F, ARGB.opaque(color), 0xFFFFFFFF)));
        }
        int gleam = x - 12 + (int) (Util.getMillis() / 14L % (width + 160));
        int from = Math.max(x, gleam);
        int to = Math.min(x + filled, gleam + 10);
        if (from < to) {
            graphics.fill(from, y, to, y + height, 0x38FFFFFF);
        }
    }

    static void scrollbar(GuiGraphics graphics, int x, int y, int height, int thumbY, int thumbHeight, int color) {
        graphics.fill(x, y, x + 3, y + height, DARK);
        graphics.fillGradient(x, thumbY, x + 3, thumbY + thumbHeight, ARGB.opaque(color), ARGB.opaque(ARGB.scaleRGB(color, 0.6F)));
        graphics.fill(x, thumbY, x + 1, thumbY + thumbHeight, ARGB.opaque(ARGB.srgbLerp(0.4F, ARGB.opaque(color), 0xFFFFFFFF)));
    }

    /** A thin golden line that fades at both ends. */
    static void line(GuiGraphics graphics, int x, int y, int width) {
        draw(graphics, "line", x, y - 1, width, 3);
    }

    static void gem(GuiGraphics graphics, int middle, int y) {
        draw(graphics, "gem", middle - 4, y - 3, 9, 7);
    }

    /** A dark plate for text over the world, with a colored edge. It fades toward the other side. */
    static void plate(GuiGraphics graphics, int x, int y, int width, int height, boolean right, int color) {
        draw(graphics, right ? "plate_right" : "plate_left", x, y, width, height);
        int edge = right ? x + width - 2 : x;
        graphics.fillGradient(edge, y, edge + 2, y + height, ARGB.opaque(color), ARGB.opaque(ARGB.scaleRGB(color, 0.65F)));
    }

    /** Text at three quarters of its size. */
    static void small(GuiGraphics graphics, Font font, Component text, float x, float y, int color, boolean shadow) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(0.75F, 0.75F);
        graphics.drawString(font, text, 0, 0, color, shadow);
        graphics.pose().popMatrix();
    }
}
