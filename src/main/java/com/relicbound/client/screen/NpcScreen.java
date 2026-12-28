package com.relicbound.client.screen;

import com.relicbound.network.ModNetwork;
import com.relicbound.network.NpcActionPacket;
import com.relicbound.npc.NpcProfession;
import com.relicbound.npc.NpcTalk;
import com.relicbound.npc.NpcTalk.Action;
import com.relicbound.npc.NpcView;
import com.relicbound.npc.VillageNpc;
import com.relicbound.quest.Quest;
import com.relicbound.village.Reputation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** A conversation: who it is on the left, what they say at the top, and what the player can do below. */
public final class NpcScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int HEIGHT = 196;
    private static final int SIDE_WIDTH = 78;
    private static final int MAIN_X = 92;
    private static final int MAIN_WIDTH = 200;
    private static final int SPEECH_Y = 8;
    private static final int SPEECH_HEIGHT = 54;
    private static final int BELOW_Y = 68;
    private static final int BUTTON_HEIGHT = 18;
    private static final int BUTTON_WIDTH = 98;
    private static final int ROW_HEIGHT = 22;
    private static final int ROWS_SHOWN = 4;
    private static final long LETTERS_PER_SECOND = 70L;

    private NpcView view;
    private int left;
    private int top;
    private boolean showQuests;
    /** The quest whose details are open, or null for the list. */
    private @Nullable String selected;
    private long speechStart = System.currentTimeMillis();

    private NpcScreen(NpcView view) {
        super(Component.literal(view.name()));
        this.view = view;
    }

    /** Opens the screen, or continues the conversation that is open already. */
    public static void show(NpcView view) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof NpcScreen open && open.view.entity() == view.entity()) {
            open.view = view;
            open.speechStart = System.currentTimeMillis();
            if (open.entry() == null) {
                open.selected = null;
            }
            open.rebuildWidgets();
        } else {
            minecraft.setScreen(new NpcScreen(view));
        }
    }

    private void send(Action action, String argument) {
        ModNetwork.sendToServer(new NpcActionPacket(this.view.entity(), action, argument));
    }

    private NpcView.@Nullable Entry entry() {
        return this.view.quests().stream().filter(entry -> entry.quest().id().equals(this.selected)).findFirst().orElse(null);
    }

    // --- Buttons ---------------------------------------------------------------------------------------------------

    @Override
    protected void init() {
        this.left = (this.width - WIDTH) / 2;
        this.top = (this.height - HEIGHT) / 2;
        if (this.showQuests) {
            this.addQuestButtons();
        } else if (this.view.question() >= 0) {
            this.addAnswer(0, Action.KIND, "kind");
            this.addAnswer(1, Action.JOKE, "joke");
            this.addAnswer(2, Action.BLUNT, "blunt");
        } else {
            this.addTopics();
        }
    }

    private void addTopics() {
        int slot = 0;
        boolean inVillage = !this.view.villageName().isEmpty();
        if (inVillage) {
            long ready = this.view.quests().stream().filter(entry -> entry.state() == NpcView.State.READY).count();
            Component text = ready > 0 ? Component.translatable("gui.relicbound.npc.quests_ready", ready) : Component.translatable("gui.relicbound.npc.quests", this.view.quests().size());
            Button quests = this.addTopic(slot++, text, () -> {
                this.showQuests = true;
                this.selected = null;
                this.rebuildWidgets();
            });
            quests.active = !this.view.quests().isEmpty();
        }
        if (this.view.profession().hasShop()) {
            this.addTopic(slot++, Component.translatable("gui.relicbound.npc.trade"), () -> this.send(Action.SHOP, ""));
        }
        if (inVillage) {
            this.addTopic(slot++, Component.translatable("gui.relicbound.npc.chat"), () -> this.send(Action.ASK, "")).active = this.view.canAsk();
        }
        this.addTopic(slot++, Component.translatable("gui.relicbound.npc.about"), () -> this.send(Action.ABOUT, ""));
        if (inVillage) {
            this.addTopic(slot++, Component.translatable("gui.relicbound.npc.village"), () -> this.send(Action.VILLAGE, ""));
        }
        this.addTopic(slot++, Component.translatable("gui.relicbound.npc.rumor"), () -> this.send(Action.RUMOR, ""));
        if (this.view.profession() == NpcProfession.STEWARD) {
            this.addTopic(slot++, Component.translatable("gui.relicbound.npc.support"), () -> this.send(Action.SUPPORT, ""))
                .setTooltip(Tooltip.create(Component.translatable("gui.relicbound.npc.support.hint", NpcTalk.SUPPORT_PRICE)));
        }
        this.addTopic(slot, Component.translatable("gui.relicbound.npc.bye"), this::onClose);
    }

    private Button addTopic(int slot, Component text, Runnable action) {
        int x = this.left + MAIN_X + slot % 2 * (BUTTON_WIDTH + 4);
        int y = this.top + BELOW_Y + 6 + slot / 2 * (BUTTON_HEIGHT + 5);
        return this.addRenderableWidget(Button.builder(text, button -> action.run()).bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT).build(RelicButton::new));
    }

    private void addAnswer(int slot, Action action, String tone) {
        Component text = Component.translatable("dialogue.relicbound.question." + this.view.question() + "." + tone);
        this.addRenderableWidget(Button.builder(text, button -> this.send(action, ""))
            .bounds(this.left + MAIN_X, this.top + BELOW_Y + 10 + slot * (BUTTON_HEIGHT + 8), MAIN_WIDTH, BUTTON_HEIGHT).build(RelicButton::new));
    }

    private void addQuestButtons() {
        NpcView.Entry entry = this.entry();
        int y = this.top + HEIGHT - BUTTON_HEIGHT - 8;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.npc.back"), button -> {
            if (this.selected != null) {
                this.selected = null;
            } else {
                this.showQuests = false;
            }
            this.rebuildWidgets();
        }).bounds(this.left + MAIN_X, y, 60, BUTTON_HEIGHT).build(RelicButton::new));
        if (entry != null && entry.state() != NpcView.State.ACTIVE) {
            boolean offer = entry.state() == NpcView.State.OFFER;
            this.addRenderableWidget(Button.builder(Component.translatable(offer ? "gui.relicbound.npc.accept" : "gui.relicbound.npc.turn_in"),
                button -> this.send(offer ? Action.ACCEPT : Action.TURN_IN, entry.quest().id())).bounds(this.left + MAIN_X + MAIN_WIDTH - 90, y, 90, BUTTON_HEIGHT).build(RelicButton::new));
        }
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        PanelStyle.panel(graphics, this.left, this.top, WIDTH, HEIGHT);
        PanelStyle.stage(graphics, this.left + 8, this.top + 8, SIDE_WIDTH, 104, this.view.profession().color());
        PanelStyle.inset(graphics, this.left + MAIN_X, this.top + SPEECH_Y, MAIN_WIDTH, SPEECH_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderSide(graphics, mouseX, mouseY);
        this.renderSpeech(graphics);
        if (this.showQuests) {
            NpcView.Entry entry = this.entry();
            if (entry == null) {
                this.renderList(graphics, mouseX, mouseY);
            } else {
                QuestPanel.render(graphics, this.font, entry.quest(), this.left + MAIN_X, this.top + BELOW_Y, MAIN_WIDTH, entry.state() != NpcView.State.OFFER, mouseX, mouseY);
            }
        }
    }

    private void renderSide(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = this.left + 8;
        if (this.minecraft.level.getEntity(this.view.entity()) instanceof VillageNpc npc) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 2, this.top + 10, x + SIDE_WIDTH - 2, this.top + 110, 40, 0.0625F, mouseX, mouseY, npc);
        }
        int y = this.top + 117;
        this.centered(graphics, Component.literal(this.view.name()), y, PanelStyle.TITLE);
        this.centered(graphics, this.view.profession().displayName(), y + 11, ARGB.opaque(this.view.profession().color()));
        this.centered(graphics, this.view.personality().displayName(), y + 22, PanelStyle.TEXT_DIM);
        if (!this.view.villageName().isEmpty()) {
            Reputation standing = Reputation.of(this.view.reputation());
            PanelStyle.line(graphics, x, y + 34, SIDE_WIDTH);
            this.centered(graphics, Component.literal(this.view.villageName()), y + 38, PanelStyle.HIGHLIGHT);
            this.centered(graphics, standing.displayName(), y + 49, PanelStyle.TEXT);
            ReputationBar.render(graphics, x + 6, y + 61, SIDE_WIDTH - 12, this.view.reputation());
            if (mouseX >= x && mouseX < x + SIDE_WIDTH && mouseY >= y + 48 && mouseY < y + 68) {
                graphics.setTooltipForNextFrame(this.font, ReputationBar.describe(this.view.reputation()), mouseX, mouseY);
            }
        }
    }

    private void centered(GuiGraphics graphics, Component text, int y, int color) {
        graphics.drawString(this.font, text, this.left + 8 + (SIDE_WIDTH - this.font.width(text)) / 2, y, color, false);
    }

    /** The text appears letter by letter. */
    private void renderSpeech(GuiGraphics graphics) {
        int letters = (int) Math.min(10000L, (System.currentTimeMillis() - this.speechStart) * LETTERS_PER_SECOND / 1000L);
        String text = this.view.speech().getString();
        List<FormattedCharSequence> lines = this.font.split(Component.literal(text), MAIN_WIDTH - 12);
        int y = this.top + SPEECH_Y + 5;
        for (FormattedCharSequence line : lines) {
            int[] shown = {letters};
            FormattedCharSequence part = sink -> line.accept((index, style, codePoint) -> shown[0]-- <= 0 || sink.accept(index, style, codePoint));
            graphics.drawString(this.font, part, this.left + MAIN_X + 6, y, PanelStyle.TEXT, false);
            letters -= this.length(line);
            if (letters <= 0) {
                break;
            }
            y += 10;
        }
    }

    private int length(FormattedCharSequence line) {
        int[] count = {0};
        line.accept((index, style, codePoint) -> {
            count[0]++;
            return true;
        });
        return count[0];
    }

    private void renderList(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = this.rowAt(mouseX, mouseY);
        for (int row = 0; row < Math.min(ROWS_SHOWN, this.view.quests().size()); row++) {
            NpcView.Entry entry = this.view.quests().get(row);
            Quest quest = entry.quest();
            int x = this.left + MAIN_X;
            int y = this.top + BELOW_Y + row * (ROW_HEIGHT + 2);
            PanelStyle.row(graphics, x, y, MAIN_WIDTH, ROW_HEIGHT, false, row == hovered, 0);
            if (entry.state() == NpcView.State.READY || quest.story()) {
                PanelStyle.frame(graphics, x, y, MAIN_WIDTH, ROW_HEIGHT, entry.state() == NpcView.State.READY ? PanelStyle.GOOD : PanelStyle.GOLD);
            }
            graphics.renderFakeItem(quest.icon(), x + 3, y + 3);
            graphics.drawString(this.font, quest.title(), x + 23, y + 3, PanelStyle.TEXT, false);
            Component state = Component.translatable("gui.relicbound.quest.state." + entry.state().name().toLowerCase(Locale.ROOT));
            graphics.drawString(this.font, state, x + 23, y + 13, entry.state() == NpcView.State.READY ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, false);
        }
    }

    // --- Input -----------------------------------------------------------------------------------------------------

    private int rowAt(double mouseX, double mouseY) {
        double y = mouseY - this.top - BELOW_Y;
        int row = (int) (y / (ROW_HEIGHT + 2));
        return this.showQuests && this.selected == null && mouseX >= this.left + MAIN_X && mouseX < this.left + MAIN_X + MAIN_WIDTH && y >= 0
            && row < Math.min(ROWS_SHOWN, this.view.quests().size()) ? row : -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        int row = this.rowAt(event.x(), event.y());
        if (row < 0) {
            // A click shows the rest of the text at once.
            this.speechStart = 0L;
            return false;
        }
        this.selected = this.view.quests().get(row).quest().id();
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        this.rebuildWidgets();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.minecraft.options.keyInventory.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        this.send(Action.BYE, "");
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
