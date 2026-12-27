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

import java.util.List;

/** Quests at the right edge of the screen: the tracked one in full, and a line for each of the others. */
public final class QuestOverlay {
    private static final int TRACKED_HEIGHT = 26;
    private static final int ROW_HEIGHT = 13;
    private static final int TITLE_WIDTH = 110;
    /** Room for the abilities in the corner below. */
    private static final int BOTTOM_MARGIN = 92;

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
        int top = graphics.guiHeight() / 4;
        graphics.fill(left, top, graphics.guiWidth(), top + TRACKED_HEIGHT, 0xA0101218);
        graphics.fill(left, top, left + 2, top + TRACKED_HEIGHT, done ? PanelStyle.GOOD : quest.story() ? 0xFFFFC24A : PanelStyle.HIGHLIGHT);
        graphics.drawString(font, quest.title(), left + 6, top + 4, 0xFFFFFFFF);
        graphics.drawString(font, goal, left + 6, top + 15, done ? PanelStyle.GOOD : 0xFFFFE27A);
        if (ClientConfig.OTHER_QUESTS.get() && ClientDungeon.status() == null) {
            renderOthers(graphics, minecraft, quest, top + TRACKED_HEIGHT + 2);
        }
    }

    private static void renderOthers(GuiGraphics graphics, Minecraft minecraft, Quest tracked, int top) {
        List<Quest> others = ClientQuests.get().active().stream().filter(quest -> !quest.id().equals(tracked.id())).toList();
        int room = Math.max(1, (graphics.guiHeight() - BOTTOM_MARGIN - top) / ROW_HEIGHT);
        // The last line says how many are missing.
        int shown = others.size() <= room ? others.size() : room - 1;
        for (int index = 0; index < shown; index++) {
            Quest quest = others.get(index);
            int progress = quest.progress(minecraft.player);
            boolean done = progress >= quest.count();
            Component count = Component.literal(progress + "/" + quest.count());
            renderRow(graphics, minecraft.font, shorten(minecraft.font, quest.title().getString()), count, top + index * ROW_HEIGHT, done ? PanelStyle.GOOD : 0xFFB8BECC);
        }
        if (shown < others.size()) {
            renderRow(graphics, minecraft.font, Component.translatable("gui.relicbound.quest.more", others.size() - shown).getString(), Component.empty(), top + shown * ROW_HEIGHT, PanelStyle.TEXT_DIM);
        }
    }

    private static void renderRow(GuiGraphics graphics, Font font, String title, Component count, int top, int color) {
        int countWidth = font.width(count);
        int left = graphics.guiWidth() - font.width(title) - countWidth - (countWidth == 0 ? 10 : 15);
        graphics.fill(left, top, graphics.guiWidth(), top + ROW_HEIGHT - 1, 0xB0101218);
        graphics.fill(left, top, left + 2, top + ROW_HEIGHT - 1, color);
        graphics.drawString(font, title, left + 6, top + 2, 0xFFE8ECF4);
        graphics.drawString(font, count, graphics.guiWidth() - countWidth - 4, top + 2, color);
    }

    private static String shorten(Font font, String text) {
        return font.width(text) <= TITLE_WIDTH ? text : font.plainSubstrByWidth(text, TITLE_WIDTH - font.width("...")) + "...";
    }
}
