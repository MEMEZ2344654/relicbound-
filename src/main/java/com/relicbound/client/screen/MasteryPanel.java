package com.relicbound.client.screen;

import com.relicbound.ability.Ability;
import com.relicbound.client.ModKeys;
import com.relicbound.mastery.Masteries;
import com.relicbound.mastery.Mastery;
import com.relicbound.mastery.WeaponArts;
import com.relicbound.mastery.WeaponType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;

/** The mastery tab of the character screen: every kind of weapon, and what it teaches. */
final class MasteryPanel {
    private static final int LIST_X = 8;
    private static final int LIST_Y = 20;
    private static final int LIST_WIDTH = 88;
    private static final int ROW = 13;
    private static final int DETAILS_X = 100;
    private static final int DETAILS_WIDTH = 148;
    private static final int REWARDS_Y = 62;
    private static final int REWARD = 18;

    /** Remembered, like the tab itself. */
    private static WeaponType chosen = WeaponType.SWORD;
    private static boolean challenges;
    private static boolean picked;

    private final Font font;
    private final int left;
    private final int top;
    private final Button viewButton;

    MasteryPanel(Font font, int left, int top, UnaryOperator<Button> add) {
        this.font = font;
        this.left = left;
        this.top = top;
        this.viewButton = add.apply(Button.builder(Component.empty(), button -> challenges = !challenges).bounds(left + 172, top + 19, 76, 14).build(RelicButton::new));
        Player player = Minecraft.getInstance().player;
        WeaponType held = player == null ? null : WeaponType.of(player.getMainHandItem());
        if (!picked && held != null) {
            // Players are most interested in what they hold.
            chosen = held;
        }
    }

    void update(boolean visible) {
        this.viewButton.visible = visible;
        this.viewButton.setMessage(Component.translatable(challenges ? "gui.relicbound.mastery.rewards" : "gui.relicbound.mastery.challenges"));
    }

    private int rowAt(double mouseX, double mouseY) {
        int row = (int) Math.floor((mouseY - this.top - LIST_Y - 2) / ROW);
        return mouseX >= this.left + LIST_X && mouseX < this.left + LIST_X + LIST_WIDTH && row >= 0 && row < WeaponType.values().length ? row : -1;
    }

    void render(GuiGraphics graphics, int mouseX, int mouseY, List<Component> hint) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        PanelStyle.inset(graphics, this.left + LIST_X, this.top + LIST_Y, LIST_WIDTH, WeaponType.values().length * ROW + 3);
        int hovered = this.rowAt(mouseX, mouseY);
        for (WeaponType type : WeaponType.values()) {
            int x = this.left + LIST_X + 2;
            int y = this.top + LIST_Y + 2 + type.ordinal() * ROW;
            PanelStyle.row(graphics, x, y, LIST_WIDTH - 4, ROW - 1, type == chosen, hovered == type.ordinal(), type.color());
            graphics.drawString(this.font, type.displayName(), x + 3, y + 2, type == chosen ? 0xFFFFFFFF : ARGB.opaque(type.color()), type == chosen);
            String level = Integer.toString(Masteries.get(player, type).level());
            graphics.drawString(this.font, level, x + LIST_WIDTH - 7 - this.font.width(level), y + 2, PanelStyle.TEXT_DIM, false);
        }

        Mastery mastery = Masteries.get(player, chosen);
        int x = this.left + DETAILS_X;
        PanelStyle.title(graphics, this.font, chosen.displayName(), x, this.top + 22);
        PanelStyle.goldBar(graphics, x, this.top + 36, DETAILS_WIDTH, 11, mastery.isMaxLevel() ? 1.0F : (float) mastery.xp() / Mastery.xpForNext(mastery.level()), chosen.color());
        Component progress = mastery.isMaxLevel() ? Component.translatable("gui.relicbound.mastery.max") : Component.translatable("gui.relicbound.mastery.progress", mastery.level());
        if (!mastery.isMaxLevel()) {
            Component xp = Component.literal(mastery.xp() + " / " + Mastery.xpForNext(mastery.level()));
            PanelStyle.small(graphics, this.font, xp, x + (DETAILS_WIDTH - this.font.width(xp) * 0.75F) / 2.0F, this.top + 39, PanelStyle.TEXT, true);
        }
        PanelStyle.small(graphics, this.font, progress, x, this.top + 50, PanelStyle.TEXT, false);
        Component bonus = Component.translatable("gui.relicbound.mastery.bonus", percent(mastery.damageBonus()), percent(mastery.speedBonus()));
        PanelStyle.small(graphics, this.font, bonus, x + DETAILS_WIDTH - this.font.width(bonus) * 0.75F, this.top + 50, PanelStyle.GOOD, false);
        PanelStyle.inset(graphics, x, this.top + REWARDS_Y - 2, DETAILS_WIDTH, 7 * REWARD + 6);
        if (challenges) {
            this.renderChallenges(graphics, mastery, x);
        } else {
            this.renderRewards(graphics, mastery, x, mouseX, mouseY, hint);
        }
    }

    private static String percent(float share) {
        return String.format("%.0f", share * 100.0F);
    }

    private void renderRewards(GuiGraphics graphics, Mastery mastery, int x, int mouseX, int mouseY, List<Component> hint) {
        for (Mastery.Reward reward : Mastery.Reward.values()) {
            int y = this.top + REWARDS_Y + 1 + reward.ordinal() * REWARD;
            boolean known = mastery.has(reward);
            boolean hovered = mouseX >= x && mouseX < x + DETAILS_WIDTH && mouseY >= y && mouseY < y + REWARD;
            if (hovered) {
                PanelStyle.draw(graphics, "row_hover", x + 2, y, DETAILS_WIDTH - 4, REWARD);
            }
            Ability art = WeaponArts.art(chosen, reward);
            if (art == null) {
                PanelStyle.draw(graphics, "gem", x + 8, y + 5, 9, 7, known ? 0xFFFFFFFF : 0xFF6A6078);
            } else {
                graphics.blit(RenderPipelines.GUI_TEXTURED, AbilityOverlay.icon(art), x + 4, y + 1, 0, 0, 16, 16, 16, 16);
                if (!known) {
                    graphics.fill(x + 4, y + 1, x + 20, y + 17, PanelStyle.VEIL);
                }
            }
            Component name = WeaponArts.rewardName(chosen, reward);
            graphics.drawString(this.font, name, x + 24, y + 5, known ? PanelStyle.TEXT : PanelStyle.TEXT_DIM, known);
            if (!known) {
                String level = Integer.toString(reward.level());
                graphics.drawString(this.font, level, x + DETAILS_WIDTH - 5 - this.font.width(level), y + 5, PanelStyle.BAD, false);
            }
            if (hovered) {
                hint.add(name.copy().withStyle(ChatFormatting.WHITE));
                hint.add(Component.translatable("gui.relicbound.mastery.kind." + reward.name().toLowerCase(Locale.ROOT), ModKeys.MASTERY.getTranslatedKeyMessage()).withStyle(ChatFormatting.GOLD));
                hint.add(WeaponArts.rewardDescription(chosen, reward).copy().withStyle(ChatFormatting.GRAY));
                if (!known) {
                    hint.add(Component.translatable("gui.relicbound.mastery.needs", reward.level()).withStyle(ChatFormatting.RED));
                }
            }
        }
    }

    private void renderChallenges(GuiGraphics graphics, Mastery mastery, int x) {
        int y = this.top + REWARDS_Y + 6;
        for (Mastery.Challenge challenge : Mastery.Challenge.values()) {
            int count = mastery.count(challenge);
            int done = challenge.done(count);
            int step = Math.min(done, challenge.steps() - 1);
            graphics.drawString(this.font, Masteries.challengeText(challenge, step), x + 6, y, done == challenge.steps() ? PanelStyle.GOOD : PanelStyle.TEXT, false);
            for (int gem = 0; gem < challenge.steps(); gem++) {
                PanelStyle.draw(graphics, "gem", x + 6 + gem * 11, y + 12, 9, 7, gem < done ? 0xFFFFFFFF : 0xFF5A5168);
            }
            PanelStyle.bar(graphics, x + 42, y + 12, 60, 7, (float) count / challenge.needed(step), chosen.color());
            PanelStyle.small(graphics, this.font, Component.literal(Math.min(count, challenge.needed(step)) + "/" + challenge.needed(step)), x + 106, y + 13, PanelStyle.TEXT_DIM, false);
            y += 30;
        }
    }

    boolean mouseClicked(double mouseX, double mouseY) {
        int row = this.rowAt(mouseX, mouseY);
        if (row < 0) {
            return false;
        }
        chosen = WeaponType.values()[row];
        picked = true;
        return true;
    }
}
