package com.relicbound.client.screen;

import com.relicbound.client.ModKeys;
import com.relicbound.client.primordial.PrimordialTooltip;
import com.relicbound.config.ServerConfig;
import com.relicbound.item.ModItems;
import com.relicbound.network.JournalActionPacket;
import com.relicbound.network.JournalActionPacket.Action;
import com.relicbound.network.ModNetwork;
import com.relicbound.primordial.ClientPrimordials;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.Primordials;
import com.relicbound.quest.ClientQuests;
import com.relicbound.quest.Quest;
import com.relicbound.village.Reputation;
import com.relicbound.village.VillageInfo;
import java.util.stream.Stream;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** The journal: active quests, villages and what they think of the player, and what is told about the elements. */
public final class JournalScreen extends Screen {
    private static final int WIDTH = 320;
    private static final int HEIGHT = 200;
    private static final int LIST_X = 8;
    private static final int LIST_WIDTH = 124;
    private static final int LIST_Y = 32;
    private static final int ROW_HEIGHT = 26;
    private static final int ROWS_SHOWN = 6;
    private static final int DETAILS_X = 140;
    private static final int DETAILS_WIDTH = 172;

    /** Remembered, so that the journal opens where the player left it. */
    private static Page page = Page.QUESTS;

    private enum Page {
        QUESTS,
        VILLAGES,
        LEGENDS
    }

    private final List<VillageInfo> villages;
    private int left;
    private int top;
    private int selected;
    private int scroll;
    private Button trackButton;
    private Button abandonButton;
    /** Giving up needs a second click. */
    private boolean sure;

    public JournalScreen(List<VillageInfo> villages) {
        super(Component.translatable("gui.relicbound.journal"));
        this.villages = villages;
    }

    @Override
    protected void init() {
        this.left = (this.width - WIDTH) / 2;
        this.top = (this.height - HEIGHT) / 2;
        this.addPage(8, "quests", Page.QUESTS);
        this.addPage(68, "villages", Page.VILLAGES);
        this.addPage(128, "legends", Page.LEGENDS);
        this.trackButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.send(Action.TRACK))
            .bounds(this.left + DETAILS_X, this.top + HEIGHT - 26, 82, 18).build(RelicButton::new));
        this.abandonButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> {
            if (this.sure) {
                this.send(Action.ABANDON);
            }
            this.sure = !this.sure;
        }).bounds(this.left + DETAILS_X + 90, this.top + HEIGHT - 26, 82, 18).build(RelicButton::new));
    }

    private void addPage(int x, String name, Page target) {
        this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.journal." + name), button -> {
            page = target;
            this.selected = 0;
            this.scroll = 0;
            this.sure = false;
            this.rebuildWidgets();
        }).bounds(this.left + x, this.top + 8, 58, 18).build(RelicButton::page)).active = page != target;
    }

    private void send(Action action) {
        Quest quest = this.quest();
        if (quest != null) {
            ModNetwork.sendToServer(new JournalActionPacket(action, quest.id()));
        }
    }

    private int size() {
        return switch (page) {
            case QUESTS -> ClientQuests.get().active().size();
            case VILLAGES -> this.villages.size();
            case LEGENDS -> PrimordialElement.values().length;
        };
    }

    private @Nullable Quest quest() {
        List<Quest> quests = ClientQuests.get().active();
        return page != Page.QUESTS || quests.isEmpty() ? null : quests.get(Math.min(this.selected, quests.size() - 1));
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        PanelStyle.panel(graphics, this.left, this.top, WIDTH, HEIGHT);
        PanelStyle.line(graphics, this.left + DETAILS_X - 4, this.top + LIST_Y - 3, DETAILS_WIDTH + 8);
        PanelStyle.inset(graphics, this.left + LIST_X, this.top + LIST_Y, LIST_WIDTH, ROWS_SHOWN * ROW_HEIGHT + 4);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Quest quest = this.quest();
        this.trackButton.visible = quest != null;
        this.abandonButton.visible = quest != null;
        if (quest != null) {
            this.trackButton.setMessage(Component.translatable(ClientQuests.get().tracked().equals(quest.id()) ? "gui.relicbound.journal.hide" : "gui.relicbound.journal.track"));
            this.abandonButton.setMessage(Component.translatable(this.sure ? "gui.relicbound.journal.sure" : "gui.relicbound.journal.abandon"));
        }
        this.scroll = Math.clamp(this.scroll, 0, Math.max(0, this.size() - ROWS_SHOWN));
        super.render(graphics, mouseX, mouseY, partialTick);
        Component summary = page == Page.LEGENDS ? Component.translatable("gui.relicbound.journal.legends_found",
                Stream.of(PrimordialElement.values()).filter(ClientPrimordials::hasFound).count(), PrimordialElement.values().length)
            : page == Page.VILLAGES ? Component.translatable("gui.relicbound.journal.known", this.villages.size())
            : Component.translatable("gui.relicbound.journal.finished", ClientQuests.get().active().size(), ServerConfig.MAX_QUESTS.get(), ClientQuests.get().total());
        graphics.drawString(this.font, summary, this.left + WIDTH - 8 - this.font.width(summary), this.top + 13, PanelStyle.TEXT_DIM, false);
        for (int row = 0; row < Math.min(ROWS_SHOWN, this.size()); row++) {
            this.renderRow(graphics, row, this.rowAt(mouseX, mouseY) == row);
        }
        if (this.size() > ROWS_SHOWN) {
            int track = ROWS_SHOWN * ROW_HEIGHT;
            int thumb = track * ROWS_SHOWN / this.size();
            PanelStyle.scrollbar(graphics, this.left + LIST_X + LIST_WIDTH + 1, this.top + LIST_Y + 2, track, this.top + LIST_Y + 2 + (track - thumb) * this.scroll / (this.size() - ROWS_SHOWN), thumb, 0xC79A4E);
        }
        if (this.size() == 0) {
            this.paragraph(graphics, Component.translatable(page == Page.VILLAGES ? "gui.relicbound.journal.no_villages" : "gui.relicbound.journal.no_quests"), LIST_Y + 2);
        } else if (quest != null) {
            this.renderQuest(graphics, quest, mouseX, mouseY);
        } else if (page == Page.VILLAGES) {
            this.renderVillage(graphics, this.villages.get(Math.min(this.selected, this.villages.size() - 1)), mouseX, mouseY);
        } else {
            this.renderLegend(graphics, PrimordialElement.values()[Math.min(this.selected, this.size() - 1)]);
        }
    }

    private void renderRow(GuiGraphics graphics, int row, boolean hovered) {
        int index = row + this.scroll;
        int x = this.left + LIST_X + 2;
        int y = this.top + LIST_Y + 2 + row * ROW_HEIGHT;
        boolean chosen = index == Math.min(this.selected, this.size() - 1);
        PanelStyle.row(graphics, x, y, LIST_WIDTH - 4, ROW_HEIGHT - 1, chosen, hovered, page == Page.LEGENDS ? PrimordialElement.values()[index].color() : PanelStyle.HIGHLIGHT);
        if (page == Page.LEGENDS) {
            this.renderLegendRow(graphics, PrimordialElement.values()[index], x, y);
        } else if (page == Page.VILLAGES) {
            VillageInfo village = this.villages.get(index);
            graphics.drawString(this.font, village.name(), x + 5, y + 4, PanelStyle.TEXT, false);
            graphics.drawString(this.font, Reputation.of(village.reputation()).displayName(), x + 5, y + 14, PanelStyle.TEXT, false);
            Component level = Component.translatable("gui.relicbound.gate.level", village.level());
            graphics.drawString(this.font, level, x + LIST_WIDTH - 9 - this.font.width(level), y + 4, PanelStyle.TEXT_DIM, false);
        } else {
            Quest quest = ClientQuests.get().active().get(index);
            graphics.renderFakeItem(quest.icon(), x + 4, y + 4);
            boolean done = quest.isDone(this.minecraft.player);
            graphics.drawString(this.font, this.shorten(quest.title().getString(), LIST_WIDTH - 32), x + 24, y + 4, quest.story() ? PanelStyle.GOLD : PanelStyle.TEXT, false);
            graphics.drawString(this.font, quest.progress(this.minecraft.player) + "/" + quest.count(), x + 24, y + 14, done ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, false);
            if (ClientQuests.get().tracked().equals(quest.id())) {
                graphics.fill(x + 1, y + 1, x + 3, y + ROW_HEIGHT - 2, 0xFFFFE27A);
            }
        }
    }

    private String shorten(String text, int width) {
        return this.font.width(text) <= width ? text : this.font.plainSubstrByWidth(text, width - this.font.width("...")) + "...";
    }

    private void renderQuest(GuiGraphics graphics, Quest quest, int mouseX, int mouseY) {
        QuestPanel.render(graphics, this.font, quest, this.left + DETAILS_X, this.top + LIST_Y + 2, DETAILS_WIDTH, true, mouseX, mouseY);
        Quest.Person person = quest.turnIn();
        Component where = Component.translatable("gui.relicbound.journal.turn_in", person.name(), person.profession().displayName(), person.villageName());
        int y = this.top + HEIGHT - 56;
        for (FormattedCharSequence line : this.font.split(where, DETAILS_WIDTH)) {
            graphics.drawString(this.font, line, this.left + DETAILS_X, y, PanelStyle.TEXT_DIM, false);
            y += 9;
        }
        graphics.drawString(this.font, this.wayTo(person.villagePos()), this.left + DETAILS_X, y, PanelStyle.TEXT_DIM, false);
    }

    /** Distance and direction, such as "240 blocks north". */
    private Component wayTo(BlockPos pos) {
        double x = pos.getX() + 0.5 - this.minecraft.player.getX();
        double z = pos.getZ() + 0.5 - this.minecraft.player.getZ();
        return Component.translatable("gui.relicbound.journal.way", (int) Math.sqrt(x * x + z * z),
            Component.translatable("gui.relicbound.direction." + Direction.getApproximateNearest(x, 0.0, z).getSerializedName()));
    }

    private void renderVillage(GuiGraphics graphics, VillageInfo village, int mouseX, int mouseY) {
        int x = this.left + DETAILS_X;
        int y = this.top + LIST_Y + 2;
        PanelStyle.title(graphics, this.font, Component.literal(village.name()), x, y);
        graphics.drawString(this.font, this.wayTo(village.pos()), x, y + 11, PanelStyle.TEXT_DIM, false);

        y += 28;
        graphics.drawString(this.font, Component.translatable("gui.relicbound.journal.level", village.level(), village.residents()), x, y, PanelStyle.TEXT, false);
        int next = village.nextLevelAt();
        PanelStyle.bar(graphics, x, y + 11, DETAILS_WIDTH, 7, next == 0 ? 1.0F : (float) village.prosperity() / next, 0xF0B848);
        graphics.drawString(this.font, next == 0 ? Component.translatable("gui.relicbound.journal.thriving") : Component.translatable("gui.relicbound.journal.prosperity", village.prosperity(), next),
            x, y + 20, PanelStyle.TEXT_DIM, false);

        y += 38;
        Reputation standing = Reputation.of(village.reputation());
        graphics.drawString(this.font, Component.translatable("gui.relicbound.journal.standing", standing.displayName()), x, y, PanelStyle.TEXT, false);
        ReputationBar.render(graphics, x, y + 12, DETAILS_WIDTH, village.reputation());
        graphics.drawString(this.font, ReputationBar.describe(village.reputation()), x, y + 20, PanelStyle.TEXT_DIM, false);
        int percent = Math.round(standing.discount() * 100.0F);
        graphics.drawString(this.font, Component.translatable(percent < 0 ? "gui.relicbound.journal.markup" : "gui.relicbound.journal.discount", Math.abs(percent)), x, y + 31,
            percent < 0 ? PanelStyle.BAD : PanelStyle.GOOD, false);

        y += 48;
        if (village.building() != null) {
            graphics.drawString(this.font, Component.translatable("gui.relicbound.journal.building", village.building().displayName()), x, y, PanelStyle.HIGHLIGHT, false);
            y += 11;
        }
        if (village.event() != null) {
            graphics.drawString(this.font, village.event().displayName(), x, y, PanelStyle.TEXT, false);
        }
    }

    private void renderLegendRow(GuiGraphics graphics, PrimordialElement element, int x, int y) {
        boolean found = ClientPrimordials.hasFound(element);
        if (found) {
            graphics.renderFakeItem(new ItemStack(ModItems.primordial(element)), x + 4, y + 4);
        } else {
            PanelStyle.slot(graphics, x + 4, y + 4);
            graphics.drawCenteredString(this.font, "?", x + 12, y + 8, ARGB.opaque(element.color()));
        }
        graphics.drawString(this.font, element.displayName(), x + 24, y + 4, PanelStyle.TEXT, false);
        graphics.drawString(this.font, Component.translatable(found ? "gui.relicbound.journal.legend_found" : "gui.relicbound.journal.legend_lost"), x + 24, y + 14,
            found ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, false);
    }

    /** What the old songs say about where an element sleeps. Who has found it can read its story too. */
    private void renderLegend(GuiGraphics graphics, PrimordialElement element) {
        boolean found = ClientPrimordials.hasFound(element);
        int y = LIST_Y + 2;
        Component title = found ? PrimordialTooltip.flowing(new ItemStack(ModItems.primordial(element)).getHoverName().getString(), element.color(), element.lightColor(), 1.0F) : element.displayName();
        y = this.paragraph(graphics, title, y) + 5;
        y = this.paragraph(graphics, element.text("riddle"), y) + 7;
        if (found) {
            this.paragraph(graphics, element.text("lore"), y);
        } else {
            this.paragraph(graphics, Component.translatable("gui.relicbound.journal.legend_level", Primordials.requiredLevel(this.minecraft.player, element, 0)), y);
        }
    }

    /** Returns where the next line would be. */
    private int paragraph(GuiGraphics graphics, Component text, int y) {
        for (FormattedCharSequence line : this.font.split(text, DETAILS_WIDTH)) {
            graphics.drawString(this.font, line, this.left + DETAILS_X, this.top + y, PanelStyle.TEXT_DIM, false);
            y += 10;
        }
        return y;
    }

    // --- Input -----------------------------------------------------------------------------------------------------

    private int rowAt(double mouseX, double mouseY) {
        double y = mouseY - this.top - LIST_Y - 2;
        int row = (int) (y / ROW_HEIGHT);
        return mouseX >= this.left + LIST_X && mouseX < this.left + LIST_X + LIST_WIDTH && y >= 0 && row < Math.min(ROWS_SHOWN, this.size()) ? row : -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        this.sure = false;
        int row = this.rowAt(event.x(), event.y());
        if (row < 0) {
            return false;
        }
        this.selected = row + this.scroll;
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.scroll -= (int) Math.signum(scrollY);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (ModKeys.JOURNAL.matches(event) || this.minecraft.options.keyInventory.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
