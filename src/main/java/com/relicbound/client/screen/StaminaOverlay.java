package com.relicbound.client.screen;

import com.relicbound.race.ActiveRace;
import com.relicbound.race.ClientRaces;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

/** The stamina bar of races that have one, above the food bar. */
public final class StaminaOverlay {
    private static final int WIDTH = 81;
    private static final int X = 10;
    private static final int Y = 58;
    private static final float LOW = 0.3F;

    private StaminaOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        int max = ClientRaces.maxStamina();
        if (max <= 0 || minecraft.player == null || minecraft.options.hideGui || minecraft.player.isSpectator()) {
            return;
        }
        ActiveRace race = ClientRaces.resolveOwn(minecraft.player);
        float share = (float) ClientRaces.stamina() / max;
        int left = graphics.guiWidth() / 2 + X;
        int top = graphics.guiHeight() - Y;
        int color = share < LOW ? PanelStyle.BAD : race == null ? PanelStyle.GOOD : ARGB.opaque(race.race().color());
        PanelStyle.goldBar(graphics, left - 1, top - 3, WIDTH + 2, 9, share, color);
        Component text = Component.translatable("gui.relicbound.stamina.bar", ClientRaces.stamina(), max);
        PanelStyle.small(graphics, minecraft.font, text, left + WIDTH - minecraft.font.width(text) * 0.75F, top - 10, PanelStyle.TEXT, true);
    }
}
