package com.relicbound.client.screen;

import com.relicbound.config.ClientConfig;
import com.relicbound.progression.ClientProgress;
import com.relicbound.progression.PlayerProgress;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/** The level bar left of the hotbar, and the banner shown on a level-up. */
public final class ProgressOverlay {
    private static final int BAR_WIDTH = 56;
    /** Distance from the middle of the screen to the bar's right end, clear of the off hand. */
    private static final int OFFSET_X = 126;
    private static final long XP_SHOWN_MILLIS = 2500;
    private static final long BANNER_MILLIS = 3500;
    private static final long BANNER_FADE_MILLIS = 500;

    private ProgressOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.player.isSpectator()) {
            return;
        }
        PlayerProgress progress = ClientProgress.get();
        if (ClientConfig.LEVEL_BAR.get()) {
            renderBar(graphics, minecraft.font, progress);
        }
        if (ClientProgress.millisSinceLevelUp() < BANNER_MILLIS) {
            renderBanner(graphics, minecraft.font, progress, ClientProgress.millisSinceLevelUp());
        }
    }

    static Component levelText(PlayerProgress progress) {
        return progress.isMaxLevel() && progress.paragon() > 0 ? Component.translatable("gui.relicbound.character.paragon", progress.paragon())
            : Component.translatable("gui.relicbound.character.level", progress.level());
    }

    private static void renderBar(GuiGraphics graphics, Font font, PlayerProgress progress) {
        int right = graphics.guiWidth() / 2 - OFFSET_X;
        int left = right - BAR_WIDTH;
        int y = graphics.guiHeight() - 8;
        float share = progress.isComplete() ? 1.0F : (float) progress.xp() / progress.xpGoal();
        PanelStyle.goldBar(graphics, left - 3, y - 4, BAR_WIDTH + 6, 10, share, 0xA06CF0);
        graphics.drawString(font, levelText(progress), left, y - 14, PanelStyle.TITLE);
        if (progress.freeStatPoints() > 0 || progress.freeSkillPoints() > 0 || RacePanel.canLearn()) {
            graphics.drawString(font, "+", right - 5, y - 14, PanelStyle.GOOD);
        }
        long age = ClientProgress.millisSinceXp();
        if (age < XP_SHOWN_MILLIS) {
            int alpha = Math.round(255 * Math.min(1.0F, (XP_SHOWN_MILLIS - age) / 600.0F));
            graphics.drawString(font, "+" + ClientProgress.recentXp() + " XP", left, y - 25, ARGB.color(Math.max(alpha, 4), 0xB98CFF));
        }
    }

    private static void renderBanner(GuiGraphics graphics, Font font, PlayerProgress progress, long age) {
        float fadeIn = Mth.clamp((float) age / BANNER_FADE_MILLIS, 0.0F, 1.0F);
        float visible = Math.min(fadeIn, Mth.clamp((float) (BANNER_MILLIS - age) / BANNER_FADE_MILLIS, 0.0F, 1.0F));
        int alpha = Math.max(Math.round(255 * visible), 4);
        float scale = 2.0F + (1.0F - fadeIn) * 0.8F;
        int y = graphics.guiHeight() / 4;

        int half = Math.round(90 * fadeIn);
        int middle = graphics.guiWidth() / 2;
        if (half > 24) {
            PanelStyle.draw(graphics, "line", middle - half, y + 20, 2 * half, 3, ARGB.color(alpha, 0xFFFFFF));
            PanelStyle.draw(graphics, "gem", middle - 4, y + 18, 9, 7, ARGB.color(alpha, 0xFFFFFF));
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(middle, y);
        graphics.pose().scale(scale, scale);
        graphics.drawCenteredString(font, progress.isMaxLevel() && progress.paragon() > 0 ? Component.translatable("gui.relicbound.level_up.paragon", progress.paragon()) : Component.translatable("gui.relicbound.level_up", progress.level()), 0, 0, ARGB.color(alpha, 0xFFE9B0));
        graphics.pose().popMatrix();
        graphics.drawCenteredString(font, Component.translatable("gui.relicbound.level_up.points", progress.freeStatPoints(), progress.freeSkillPoints(), RacePanel.freePoints()),
            middle, y + 26, ARGB.color(alpha, 0xD5DCE8));
    }
}
