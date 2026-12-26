package com.relicbound.client.screen;

import com.relicbound.config.ClientConfig;
import com.relicbound.dungeon.ClientDungeon;
import com.relicbound.quest.ClientQuests;
import com.relicbound.quest.Quest;
import com.relicbound.quest.QuestType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The tracked quest at the right edge of the screen. */
public final class QuestOverlay {
    private QuestOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        Quest quest = ClientQuests.get().trackedQuest();
        if (quest == null || minecraft.player == null || minecraft.options.hideGui || minecraft.getDebugOverlay().showDebugScreen()
            || !ClientConfig.QUEST_TRACKER.get() || ClientDungeon.status() != null && quest.type() != QuestType.DUNGEON) {
            return;
        }
        Font font = minecraft.font;
        int progress = quest.progress(minecraft.player);
        boolean done = progress >= quest.count();
        Component goal = done ? Component.translatable("gui.relicbound.quest.return", quest.turnIn().name(), quest.turnIn().villageName())
            : quest.objective().copy().append(" " + progress + "/" + quest.count());
        int width = Math.max(font.width(quest.title()), font.width(goal)) + 11;
        int left = graphics.guiWidth() - width;
        int top = graphics.guiHeight() / 3;
        graphics.fill(left, top, graphics.guiWidth(), top + 26, 0xA0101218);
        graphics.fill(left, top, left + 2, top + 26, done ? PanelStyle.GOOD : quest.story() ? 0xFFFFC24A : PanelStyle.HIGHLIGHT);
        graphics.drawString(font, quest.title(), left + 6, top + 4, 0xFFFFFFFF);
        graphics.drawString(font, goal, left + 6, top + 15, done ? PanelStyle.GOOD : 0xFFFFE27A);
    }
}
