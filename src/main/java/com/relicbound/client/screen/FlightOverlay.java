package com.relicbound.client.screen;

import com.relicbound.race.ActiveRace;
import com.relicbound.race.ClientRaces;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;

/** A small bar below the crosshair that shows how tired the player's wings are. Hidden while they are rested. */
public final class FlightOverlay {
    private static final int WIDTH = 50;
    private static final float LOW = 0.25F;

    private FlightOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        float share = ClientRaces.flightShare();
        if (share >= 1.0F || minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        ActiveRace race = ClientRaces.resolveOwn(minecraft.player);
        int left = (graphics.guiWidth() - WIDTH) / 2;
        int top = graphics.guiHeight() / 2 + 14;
        int color = share < LOW ? PanelStyle.BAD : race == null ? 0xFFFFFFFF : ARGB.opaque(race.race().color());
        graphics.fill(left - 1, top - 1, left + WIDTH + 1, top + 4, 0xB0101218);
        graphics.fill(left, top, left + Math.round(WIDTH * share), top + 3, color);
    }
}
