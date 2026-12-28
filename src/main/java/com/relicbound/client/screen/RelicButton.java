package com.relicbound.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** A button in the style of the mod. Used with {@code Button.builder(...).build(RelicButton::new)}. */
final class RelicButton extends Button {
    private static final int MARGIN = 5;

    /** Whether it stands for a page, and shines while that page is open instead of looking switched off. */
    private final boolean page;

    RelicButton(Button.Builder builder) {
        this(builder, false);
    }

    private RelicButton(Button.Builder builder, boolean page) {
        super(builder);
        this.page = page;
    }

    static RelicButton page(Button.Builder builder) {
        return new RelicButton(builder, true);
    }

    @Override
    protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean open = this.page && !this.active;
        boolean lit = this.active && this.isHoveredOrFocused();
        PanelStyle.draw(graphics, open ? "button_page" : !this.active ? "button_off" : lit ? "button_hover" : "button", this.getX(), this.getY(), this.getWidth(), this.getHeight());
        Font font = Minecraft.getInstance().font;
        // Not getMessage(): that one is gray while the button is switched off.
        Component text = this.message;
        int color = open || lit ? 0xFFFFF4D6 : this.active ? PanelStyle.TEXT : 0xFF766C84;
        // Long words, for example in other languages, are made smaller until they fit.
        float scale = Mth.clamp((this.getWidth() - 2.0F * MARGIN) / font.width(text), 0.5F, 1.0F);
        graphics.pose().pushMatrix();
        graphics.pose().translate(this.getX() + this.getWidth() / 2.0F, this.getY() + this.getHeight() / 2.0F);
        graphics.pose().scale(scale, scale);
        graphics.drawString(font, text, -font.width(text) / 2, -4, color, this.active || open);
        graphics.pose().popMatrix();
    }
}
