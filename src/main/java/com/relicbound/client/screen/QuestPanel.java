package com.relicbound.client.screen;

import com.relicbound.quest.Quest;
import com.relicbound.quest.QuestRewards;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** The details of one quest: what it is about, how far it is, and what it gives. */
final class QuestPanel {
    private QuestPanel() {
    }

    static void render(GuiGraphics graphics, Font font, Quest quest, int x, int y, int width, boolean taken, int mouseX, int mouseY) {
        graphics.drawString(font, quest.title(), x, y, quest.story() ? PanelStyle.GOLD : PanelStyle.TITLE, true);
        PanelStyle.line(graphics, x, y + 11, width);
        y += 15;
        for (FormattedCharSequence line : font.split(quest.description(), width)) {
            graphics.drawString(font, line, x, y, PanelStyle.TEXT_DIM, false);
            y += 9;
        }
        y += 3;
        int progress = taken ? quest.progress(Minecraft.getInstance().player) : 0;
        boolean done = taken && progress >= quest.count();
        Component count = Component.literal(" " + progress + "/" + quest.count());
        for (FormattedCharSequence line : font.split(quest.objective().copy().append(count), width)) {
            graphics.drawString(font, line, x, y, done ? PanelStyle.GOOD : PanelStyle.HIGHLIGHT, false);
            y += 9;
        }
        renderRewards(graphics, font, quest.rewards(), x, y + 3, mouseX, mouseY);
    }

    private static void renderRewards(GuiGraphics graphics, Font font, QuestRewards rewards, int x, int y, int mouseX, int mouseY) {
        graphics.drawString(font, Component.translatable("gui.relicbound.quest.rewards", rewards.xp(), rewards.reputation()), x, y, PanelStyle.GOOD, false);
        List<ItemStack> items = new ArrayList<>();
        if (rewards.emeralds() > 0) {
            items.add(new ItemStack(Items.EMERALD, rewards.emeralds()));
        }
        rewards.items().forEach(reward -> items.add(reward.stack()));
        int slot = x;
        for (ItemStack stack : items) {
            PanelStyle.slot(graphics, slot, y + 10);
            graphics.renderFakeItem(stack, slot, y + 10);
            graphics.renderItemDecorations(font, stack, slot, y + 10);
            if (mouseX >= slot && mouseX < slot + 16 && mouseY >= y + 10 && mouseY < y + 26) {
                graphics.setTooltipForNextFrame(font, stack, mouseX, mouseY);
            }
            slot += 20;
        }
        if (rewards.gear() >= 0) {
            graphics.drawString(font, Component.translatable("gui.relicbound.quest.gear"), slot + 2, y + 15, 0xFF6FC8FF, false);
        }
    }
}
