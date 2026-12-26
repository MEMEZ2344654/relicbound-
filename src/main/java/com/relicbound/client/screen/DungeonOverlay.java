package com.relicbound.client.screen;

import com.relicbound.boss.DungeonBoss;
import com.relicbound.config.ClientConfig;
import com.relicbound.dungeon.ClientDungeon;
import com.relicbound.dungeon.DungeonStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

/** Lives, seals and the current goal inside a dungeon, and the health bars of bosses. */
public final class DungeonOverlay {
    private static final double BOSS_RANGE = 48.0;
    private static final int BAR_WIDTH = 200;
    private static final int BAR_Y = 18;

    /** The part of the bar that was just lost fades out slowly behind the real one. */
    private static UUID shownBoss;
    private static float trailingHealth;

    private DungeonOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }
        DungeonBoss boss = nearestBoss(minecraft);
        DungeonStatus status = ClientDungeon.status();
        if (status != null && ClientConfig.DUNGEON_INFO.get() && !minecraft.getDebugOverlay().showDebugScreen()) {
            renderStatus(graphics, minecraft.font, status, boss != null);
        }
        if (boss != null) {
            renderBoss(graphics, minecraft.font, boss, delta.getRealtimeDeltaTicks());
        }
    }

    private static void renderStatus(GuiGraphics graphics, Font font, DungeonStatus status, boolean hasBossBar) {
        Component title = status.type().displayName();
        Component goal = status.goal().text();
        Component seals = Component.translatable("gui.relicbound.dungeon.seals", status.brokenSeals(), status.seals());
        int width = Math.max(110, Math.max(font.width(title) + 12, Math.max(font.width(goal), font.width(seals) + 6 * status.lives() + 14) + 12));
        // On small screens the boss's health bar needs the space at the top.
        boolean overlaps = hasBossBar && 4 + width > graphics.guiWidth() / 2 - BAR_WIDTH / 2 - 10;
        int top = overlaps ? BAR_Y + 14 : 4;
        graphics.fill(4, top, 4 + width, top + 40, 0xA0101218);
        graphics.fill(4, top, 6, top + 40, ARGB.opaque(status.difficulty().color()));
        graphics.drawString(font, title, 10, top + 4, 0xFFFFFFFF);
        graphics.drawString(font, seals, 10, top + 16, PanelStyle.TEXT);
        int lives = 4 + width - 5 - 7 * status.lives();
        for (int life = 0; life < status.lives(); life++) {
            renderLife(graphics, lives + life * 7, top + 17);
        }
        graphics.drawString(font, goal, 10, top + 28, 0xFFFFE27A);
    }

    /** A tiny heart. */
    private static void renderLife(GuiGraphics graphics, int x, int y) {
        int color = 0xFFFF5A5A;
        graphics.fill(x, y, x + 2, y + 1, color);
        graphics.fill(x + 3, y, x + 5, y + 1, color);
        graphics.fill(x, y + 1, x + 5, y + 3, color);
        graphics.fill(x + 1, y + 3, x + 4, y + 4, color);
        graphics.fill(x + 2, y + 4, x + 3, y + 5, color);
    }

    private static DungeonBoss nearestBoss(Minecraft minecraft) {
        DungeonBoss nearest = null;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof DungeonBoss boss && boss.isAlive() && boss.distanceTo(minecraft.player) < BOSS_RANGE
                && (nearest == null || boss.distanceToSqr(minecraft.player) < nearest.distanceToSqr(minecraft.player))) {
                nearest = boss;
            }
        }
        return nearest;
    }

    private static void renderBoss(GuiGraphics graphics, Font font, DungeonBoss boss, float ticks) {
        float health = Mth.clamp(boss.getHealth() / boss.getMaxHealth(), 0.0F, 1.0F);
        if (!boss.getUUID().equals(shownBoss)) {
            shownBoss = boss.getUUID();
            trailingHealth = health;
        }
        trailingHealth = Math.max(health, trailingHealth - 0.006F * ticks);

        int left = graphics.guiWidth() / 2 - BAR_WIDTH / 2;
        int color = ARGB.opaque(boss.color());
        int frame = boss.isEnraged() ? 0xFFFF5A4A : 0xFFD9A83A;
        graphics.fill(left - 3, BAR_Y - 2, left + BAR_WIDTH + 3, BAR_Y + 8, 0xFF0E1016);
        graphics.fill(left - 2, BAR_Y - 1, left + BAR_WIDTH + 2, BAR_Y + 7, frame);
        graphics.fill(left - 1, BAR_Y, left + BAR_WIDTH + 1, BAR_Y + 6, 0xFF171A22);
        graphics.fill(left, BAR_Y + 1, left + Math.round(BAR_WIDTH * trailingHealth), BAR_Y + 5, 0xFFE8E2D0);
        int filled = Math.round(BAR_WIDTH * health);
        graphics.fill(left, BAR_Y + 1, left + filled, BAR_Y + 5, color);
        graphics.fill(left, BAR_Y + 1, left + filled, BAR_Y + 2, ARGB.opaque(ARGB.scaleRGB(boss.color(), 1.3F)));
        graphics.fill(left, BAR_Y + 4, left + filled, BAR_Y + 5, ARGB.opaque(ARGB.scaleRGB(boss.color(), 0.6F)));
        // At this mark the boss becomes enraged.
        graphics.fill(left + BAR_WIDTH / 2, BAR_Y, left + BAR_WIDTH / 2 + 1, BAR_Y + 6, frame);
        for (int end : new int[] {left - 7, left + BAR_WIDTH + 2}) {
            graphics.fill(end + 1, BAR_Y - 1, end + 4, BAR_Y + 7, 0xFF0E1016);
            graphics.fill(end, BAR_Y, end + 5, BAR_Y + 6, 0xFF0E1016);
            graphics.fill(end + 1, BAR_Y + 1, end + 4, BAR_Y + 5, color);
        }
        graphics.drawCenteredString(font, boss.getDisplayName(), graphics.guiWidth() / 2, BAR_Y - 13, 0xFFFFFFFF);
    }
}
