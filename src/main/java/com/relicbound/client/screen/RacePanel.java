package com.relicbound.client.screen;

import com.relicbound.network.ModNetwork;
import com.relicbound.network.RaceActionPacket;
import com.relicbound.progression.ClientProgress;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.ClientRaces;
import com.relicbound.race.Race;
import com.relicbound.race.Requirements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/** The race tab of the character screen: what the player is, and what they can become. */
final class RacePanel {
    private static final int REFRESH_MILLIS = 1000;
    private static final int NODE = 20;
    private static final int CONTENT_X = 84;
    private static final int CONTENT_WIDTH = 164;
    private static final int LIST_TOP = 82;
    private static final int LIST_BOTTOM = 171;

    private static boolean evolutionView;

    private final Font font;
    private final int left;
    private final int top;
    private final RaceDetails details;
    private final Button evolveButton;
    private final Button chooseButton;
    private final Button viewButton;
    private int previewStage = -1;
    private long nextRefresh;
    private int scroll;
    private int scrollLimit;

    RacePanel(Font font, int left, int top, UnaryOperator<Button> add) {
        this.font = font;
        this.left = left;
        this.top = top;
        this.details = new RaceDetails(font, left + CONTENT_X, top + 36, CONTENT_WIDTH, 156);
        this.evolveButton = add.apply(Button.builder(Component.translatable("gui.relicbound.race.evolve"),
            button -> this.send(RaceActionPacket.Action.EVOLVE)).bounds(left + CONTENT_X, top + 174, CONTENT_WIDTH, 18).build());
        this.chooseButton = add.apply(Button.builder(Component.translatable("gui.relicbound.race.select"),
            button -> {
                this.send(RaceActionPacket.Action.OPEN_MENU);
                Minecraft.getInstance().setScreen(null);
            }).bounds(left + 58, top + 100, 140, 20).build());
        this.viewButton = add.apply(Button.builder(Component.empty(), button -> {
            evolutionView = !evolutionView;
            this.previewStage = -1;
        }).bounds(left + 8, top + 174, 72, 18).build());
    }

    private void send(RaceActionPacket.Action action) {
        ModNetwork.sendToServer(new RaceActionPacket(action, "", ""));
    }

    private static @Nullable ActiveRace own() {
        var player = Minecraft.getInstance().player;
        return player == null ? null : ClientRaces.resolveOwn(player);
    }

    static ItemStack icon() {
        ActiveRace own = own();
        return new ItemStack(own == null ? Items.NETHER_STAR.builtInRegistryHolder() : own.race().icon());
    }

    void setVisible(boolean visible) {
        ActiveRace own = own();
        boolean decided = own != null && !own.needsElement();
        this.viewButton.visible = visible && decided;
        this.viewButton.setMessage(Component.translatable(evolutionView ? "gui.relicbound.race.view.abilities" : "gui.relicbound.race.view.evolution"));
        this.chooseButton.visible = visible && !decided;
        this.chooseButton.setMessage(Component.translatable(own == null ? "gui.relicbound.race.select" : "gui.relicbound.race." + own.race().elementKind() + ".select"));
        this.evolveButton.visible = visible && evolutionView && decided && !own.isFinal();
        List<Requirements.Status> requirements = ClientRaces.requirements();
        this.evolveButton.active = !requirements.isEmpty() && requirements.stream().allMatch(Requirements.Status::isMet);
        if (!visible) {
            this.close();
        }
    }

    /** Stops showing the player in another form. */
    void close() {
        this.previewStage = -1;
        ClientRaces.setPreview(null);
    }

    void render(GuiGraphics graphics, int mouseX, int mouseY, List<Component> hint) {
        ActiveRace own = own();
        if (own == null || own.needsElement()) {
            this.centered(graphics, Component.translatable(own == null ? "gui.relicbound.race.none" : "gui.relicbound.race." + own.race().elementKind() + ".none"), 80, PanelStyle.TEXT_DIM);
            return;
        }
        long now = System.currentTimeMillis();
        if (now > this.nextRefresh) {
            this.nextRefresh = now + REFRESH_MILLIS;
            this.send(RaceActionPacket.Action.REQUIREMENTS);
        }
        ActiveRace shown = this.previewStage < 0 ? own : own.withStage(this.previewStage);
        ClientRaces.setPreview(shown);
        int color = ARGB.opaque(own.race().color());

        PanelStyle.inset(graphics, this.left + 8, this.top + 18, 72, 112);
        graphics.fillGradient(this.left + 9, this.top + 19, this.left + 79, this.top + 129, 0x00000000, ARGB.color(70, own.race().color()));
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, this.left + 9, this.top + 19, this.left + 79, this.top + 129, 42, 0.0625F, mouseX, mouseY, Minecraft.getInstance().player);
        if (own.element() != null) {
            graphics.drawCenteredString(this.font, own.element().displayName(), this.left + 44, this.top + 119, ARGB.opaque(own.element().color()));
        }
        this.text(graphics, Component.translatable("gui.relicbound.character.level", ClientProgress.get().level()), 8, 134, PanelStyle.TEXT);
        this.text(graphics, own.race().rarity().displayName(), 8, 145, ARGB.opaque(own.race().rarity().color()));
        this.text(graphics, Component.translatable("gui.relicbound.race.form_of", own.stage() + 1, own.race().forms().size()), 8, 156, PanelStyle.TEXT_DIM);

        this.text(graphics, Race.name(own.id()), CONTENT_X, 19, color);
        Component form = shown.formName();
        graphics.drawString(this.font, form, this.left + 248 - this.font.width(form), this.top + 19, PanelStyle.HIGHLIGHT, false);
        if (evolutionView) {
            this.renderEvolution(graphics, own, shown, mouseX, mouseY, hint);
        } else {
            this.details.show(own, ClientProgress.get().level(), false);
            this.details.render(graphics, own.race().color());
        }
    }

    private void renderEvolution(GuiGraphics graphics, ActiveRace own, ActiveRace shown, int mouseX, int mouseY, List<Component> hint) {
        PanelStyle.inset(graphics, this.left + CONTENT_X, this.top + 32, CONTENT_WIDTH, 34);
        int forms = own.race().forms().size();
        for (int stage = 0; stage < forms; stage++) {
            int x = this.nodeX(stage, forms);
            int y = this.top + 39;
            boolean reached = stage <= own.stage();
            if (stage > 0) {
                graphics.fill(this.nodeX(stage - 1, forms) + NODE, y + NODE / 2 - 1, x, y + NODE / 2 + 1, reached ? ARGB.opaque(own.race().color()) : 0xFF3A4150);
            }
            graphics.fill(x, y, x + NODE, y + NODE, stage == shown.stage() ? 0xFFFFFFFF : reached ? ARGB.opaque(own.race().color()) : 0xFF3A4150);
            graphics.fill(x + 1, y + 1, x + NODE - 1, y + NODE - 1, reached ? ARGB.opaque(ARGB.scaleRGB(own.race().color(), 0.35F)) : 0xFF20242E);
            graphics.drawCenteredString(this.font, reached && stage < own.stage() ? "\u2714" : Integer.toString(stage + 1), x + NODE / 2, y + 6, reached ? 0xFFFFFFFF : PanelStyle.TEXT_DIM);
            if (mouseX >= x && mouseX < x + NODE && mouseY >= y && mouseY < y + NODE) {
                hint.add(own.race().formName(own.id(), stage).withStyle(ChatFormatting.WHITE));
                hint.addAll(gains(own, stage));
                hint.add(Component.translatable("gui.relicbound.race.click_preview").withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        int y = 70;
        if (own.isFinal()) {
            this.text(graphics, Component.translatable("gui.relicbound.race.final"), CONTENT_X, y, PanelStyle.GOOD);
            return;
        }
        this.text(graphics, Component.translatable("gui.relicbound.race.next", own.race().formName(own.id(), own.stage() + 1)), CONTENT_X, y, PanelStyle.TEXT);
        this.renderRequirements(graphics, own);
    }

    /** Scrolls if there is more than fits. */
    private void renderRequirements(GuiGraphics graphics, ActiveRace own) {
        int x = this.left + CONTENT_X;
        int width = CONTENT_WIDTH - 6;
        graphics.enableScissor(x, this.top + LIST_TOP, x + CONTENT_WIDTH, this.top + LIST_BOTTOM);
        int y = this.top + LIST_TOP - this.scroll;
        for (Requirements.Status status : ClientRaces.requirements()) {
            Component count = Component.literal(status.done() + "/" + status.needed());
            graphics.drawString(this.font, count, x + width - this.font.width(count), y, status.isMet() ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, false);
            for (FormattedCharSequence line : this.font.split(status.text(), width - 6 - this.font.width(count))) {
                graphics.drawString(this.font, line, x, y, status.isMet() ? PanelStyle.GOOD : PanelStyle.TEXT, false);
                y += 9;
            }
            graphics.fill(x, y, x + width, y + 2, 0xFF171A22);
            graphics.fill(x, y, x + width * status.done() / Math.max(1, status.needed()), y + 2, status.isMet() ? PanelStyle.GOOD : ARGB.opaque(own.race().color()));
            y += 5;
        }
        graphics.disableScissor();
        int view = LIST_BOTTOM - LIST_TOP;
        int content = y + this.scroll - this.top - LIST_TOP;
        this.scrollLimit = Math.max(0, content - view);
        this.scroll = Math.min(this.scroll, this.scrollLimit);
        if (this.scrollLimit > 0) {
            int bar = view * view / content;
            int barTop = this.top + LIST_TOP + (view - bar) * this.scroll / this.scrollLimit;
            graphics.fill(this.left + 245, this.top + LIST_TOP, this.left + 248, this.top + LIST_BOTTOM, PanelStyle.DARK);
            graphics.fill(this.left + 245, barTop, this.left + 248, barTop + bar, ARGB.opaque(own.race().color()));
        }
    }

    /** What a form adds, for its tooltip. */
    private static List<Component> gains(ActiveRace own, int stage) {
        List<Component> lines = new ArrayList<>();
        own.race().form(stage).stats().entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> lines.add(
            Component.translatable("gui.relicbound.race.stat", (entry.getValue() > 0 ? "+" : "") + entry.getValue(), entry.getKey().displayName()).withStyle(entry.getValue() > 0 ? ChatFormatting.GREEN : ChatFormatting.RED)));
        own.race().abilities().stream().filter(unlock -> unlock.stage() == stage).forEach(unlock -> lines.add(unlock.ability().displayName().copy().withStyle(ChatFormatting.LIGHT_PURPLE)));
        own.race().traits().stream().filter(trait -> trait.stage() == stage && !trait.weakness()).forEach(trait -> lines.add(trait.displayName().copy().withStyle(ChatFormatting.GOLD)));
        return lines;
    }

    private int nodeX(int stage, int forms) {
        int room = CONTENT_WIDTH - 20 - NODE;
        return this.left + CONTENT_X + 10 + (forms == 1 ? room / 2 : room * stage / (forms - 1));
    }

    private void text(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(this.font, text, this.left + x, this.top + y, color, false);
    }

    private void centered(GuiGraphics graphics, Component text, int y, int color) {
        graphics.drawString(this.font, text, this.left + 128 - this.font.width(text) / 2, this.top + y, color, false);
    }

    boolean mouseClicked(double mouseX, double mouseY) {
        ActiveRace own = own();
        if (own == null || !evolutionView || mouseY < this.top + 39 || mouseY >= this.top + 39 + NODE) {
            return false;
        }
        for (int stage = 0; stage < own.race().forms().size(); stage++) {
            int x = this.nodeX(stage, own.race().forms().size());
            if (mouseX >= x && mouseX < x + NODE) {
                this.previewStage = stage == own.stage() ? -1 : stage;
                return true;
            }
        }
        return false;
    }

    boolean mouseScrolled(double amount) {
        if (evolutionView) {
            this.scroll = Math.clamp(this.scroll - (int) Math.round(amount * 14.0), 0, this.scrollLimit);
        } else {
            this.details.scrollBy(amount);
        }
        return true;
    }
}
