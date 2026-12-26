package com.relicbound.client.screen;

import com.relicbound.village.Reputation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

/** Shows how far a player is from the next standing. */
final class ReputationBar {
    private ReputationBar() {
    }

    private static Reputation next(Reputation standing) {
        return standing == Reputation.EXALTED ? null : Reputation.values()[standing.ordinal() + 1];
    }

    static void render(GuiGraphics graphics, int x, int y, int width, int points) {
        Reputation standing = Reputation.of(points);
        Reputation next = next(standing);
        float share = next == null ? 1.0F : (float) (points - standing.from()) / (next.from() - standing.from());
        graphics.fill(x - 1, y - 1, x + width + 1, y + 4, PanelStyle.DARK);
        graphics.fill(x, y, x + width, y + 3, PanelStyle.INSET);
        graphics.fill(x, y, x + Math.round(width * Math.clamp(share, 0.0F, 1.0F)), y + 3, ARGB.opaque(standing.color()));
    }

    static Component describe(int points) {
        Reputation next = next(Reputation.of(points));
        return next == null ? Component.translatable("gui.relicbound.reputation.highest", points)
            : Component.translatable("gui.relicbound.reputation.next", points, next.from(), next.displayName());
    }
}
