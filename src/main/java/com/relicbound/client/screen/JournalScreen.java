package com.relicbound.client.screen;

import com.relicbound.client.ModKeys;
import com.relicbound.config.ServerConfig;
import com.relicbound.network.JournalActionPacket;
import com.relicbound.network.JournalActionPacket.Action;
import com.relicbound.network.ModNetwork;
import com.relicbound.quest.ClientQuests;
import com.relicbound.quest.Quest;
import com.relicbound.village.Reputation;
import com.relicbound.village.VillageInfo;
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
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** The journal: active quests on one page, villages and what they think of the player on the other. */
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
    private static boolean showVillages;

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
        this.addPage(8, "quests", false);
        this.addPage(82, "villages", true);
        this.trackButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.send(Action.TRACK))
            .bounds(this.left + DETAILS_X, this.top + HEIGHT - 26, 82, 18).build());
        this.abandonButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> {
            if (this.sure) {
                this.send(Action.ABANDON);
            }
            this.sure = !this.sure;
        }).bounds(this.left + DETAILS_X + 90, this.top + HEIGHT - 26, 82, 18).build());
    }

    private void addPage(int x, String name, boolean page) {
        this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.journal." + name), button -> {
            showVillages = page;
            this.selected = 0;
            this.scroll = 0;
            this.sure = false;
            this.rebuildWidgets();
        }).bounds(this.left + x, this.top + 8, 70, 18).build()).active = showVillages != page;
    }

    private void send(Action action) {
        Quest quest = this.quest();
        if (quest != null) {
            ModNetwork.sendToServer(new JournalActionPacket(action, quest.id()));
        }
    }

    private int size() {
        return showVillages ? this.villages.size() : ClientQuests.get().active().size();
    }

    private @Nullable Quest quest() {
        List<Quest> quests = ClientQuests.get().active();
        return showVillages || quests.isEmpty() ? null : quests.get(Math.min(this.selected, quests.size() - 1));
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        PanelStyle.panel(graphics, this.left, this.top, WIDTH, HEIGHT);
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
        Component summary = showVillages ? Component.translatable("gui.relicbound.journal.known", this.villages.size())
            : Component.translatable("gui.relicbound.journal.finished", ClientQuests.get().active().size(), ServerConfig.MAX_QUESTS.get(), ClientQuests.get().total());
        graphics.drawString(this.font, summary, this.left + WIDTH - 8 - this.font.width(summary), this.top + 13, PanelStyle.TEXT_DIM, false);
        for (int row = 0; row < Math.min(ROWS_SHOWN, this.size()); row++) {
            this.renderRow(graphics, row, this.rowAt(mouseX, mouseY) == row);
        }
        if (this.size() == 0) {
            this.paragraph(graphics, Component.translatable(showVillages ? "gui.relicbound.journal.no_villages" : "gui.relicbound.journal.no_quests"), LIST_Y + 2);
        } else if (quest != null) {
            this.renderQuest(graphics, quest, mouseX, mouseY);
        } else if (showVillages) {
            this.renderVillage(graphics, this.villages.get(Math.min(this.selected, this.villages.size() - 1)), mouseX, mouseY);
        }
    }

    private void renderRow(GuiGraphics graphics, int row, boolean hovered) {
        int index = row + this.scroll;
        int x = this.left + LIST_X + 2;
        int y = this.top + LIST_Y + 2 + row * ROW_HEIGHT;
        boolean chosen = index == Math.min(this.selected, this.size() - 1);
        int frame = chosen ? PanelStyle.HIGHLIGHT : 0xFF2B303C;
        PanelStyle.box(graphics, x, y, LIST_WIDTH - 4, ROW_HEIGHT - 1, chosen ? 0xFF3A3357 : hovered ? 0xFF2A3040 : 0xFF1C2029, frame, frame);
        if (showVillages) {
            VillageInfo village = this.villages.get(index);
            graphics.drawString(this.font, village.name(), x + 5, y + 4, PanelStyle.TEXT, false);
            graphics.drawString(this.font, Reputation.of(village.reputation()).displayName(), x + 5, y + 14, PanelStyle.TEXT, false);
            Component level = Component.translatable("gui.relicbound.gate.level", village.level());
            graphics.drawString(this.font, level, x + LIST_WIDTH - 9 - this.font.width(level), y + 4, PanelStyle.TEXT_DIM, false);
        } else {
            Quest quest = ClientQuests.get().active().get(index);
            graphics.renderFakeItem(quest.icon(), x + 4, y + 4);
            boolean done = quest.isDone(this.minecraft.player);
            graphics.drawString(this.font, this.shorten(quest.title().getString(), LIST_WIDTH - 32), x + 24, y + 4, quest.story() ? 0xFFFFC24A : PanelStyle.TEXT, false);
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
        graphics.drawString(this.font, village.name(), x, y, 0xFFFFC24A, false);
        graphics.drawString(this.font, this.wayTo(village.pos()), x, y + 11, PanelStyle.TEXT_DIM, false);

        y += 28;
        graphics.drawString(this.font, Component.translatable("gui.relicbound.journal.level", village.level(), village.residents()), x, y, PanelStyle.TEXT, false);
        int next = village.nextLevelAt();
        graphics.fill(x - 1, y + 11, x + DETAILS_WIDTH + 1, y + 17, PanelStyle.DARK);
        graphics.fill(x, y + 12, x + (next == 0 ? DETAILS_WIDTH : Math.min(DETAILS_WIDTH, DETAILS_WIDTH * village.prosperity() / next)), y + 16, 0xFFFFC24A);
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

    private void paragraph(GuiGraphics graphics, Component text, int y) {
        for (FormattedCharSequence line : this.font.split(text, DETAILS_WIDTH)) {
            graphics.drawString(this.font, line, this.left + DETAILS_X, this.top + y, PanelStyle.TEXT_DIM, false);
            y += 10;
        }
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
