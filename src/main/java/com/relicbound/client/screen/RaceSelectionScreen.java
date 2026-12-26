package com.relicbound.client.screen;

import com.relicbound.network.ModNetwork;
import com.relicbound.network.RaceActionPacket;
import com.relicbound.progression.ClientProgress;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.ClientRaces;
import com.relicbound.race.Race;
import com.relicbound.race.RaceElement;
import com.relicbound.race.Requirements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Where players choose their race, and a variant of it if it has some. When they have to, the only other way out is the game menu. */
public final class RaceSelectionScreen extends Screen {
    private static final int WIDTH = 316;
    private static final int HEIGHT = 222;

    private static final int LIST_X = 8;
    private static final int LIST_Y = 20;
    private static final int LIST_WIDTH = 92;
    private static final int ROW = 21;
    private static final int ROWS = 9;
    private static final int PREVIEW_X = 106;
    private static final int PREVIEW_WIDTH = 74;
    private static final int PREVIEW_HEIGHT = 112;
    private static final int DETAILS_X = 186;

    private static @Nullable String lastSelected;

    private int left;
    private int top;
    private int selected;
    private int firstRow;
    private boolean confirming;
    /** Whether the player is choosing a variant of the selected race. */
    private boolean choosingElement;
    private int selectedElement;
    private RaceDetails details;
    private Button chooseButton;
    private Button yesButton;
    private Button noButton;
    private Button backButton;

    private RaceSelectionScreen() {
        super(Component.translatable("gui.relicbound.race.select"));
        List<ClientRaces.Choice> choices = ClientRaces.choices();
        for (int index = 0; index < choices.size(); index++) {
            if (choices.get(index).id().toString().equals(lastSelected)) {
                this.selected = index;
            }
        }
        // Players who have their race already only choose the variant.
        this.choosingElement = hasRace();
    }

    /** Called every tick. Opens the menu when the server asks for it, and closes it once the choice is made. */
    public static void update() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        boolean open = minecraft.screen instanceof RaceSelectionScreen;
        ActiveRace own = ClientRaces.resolveOwn(minecraft.player);
        if (own != null && !own.needsElement()) {
            ClientRaces.chosen();
            if (open) {
                minecraft.setScreen(null);
            }
            return;
        }
        boolean requested = ClientRaces.takeMenu();
        // Death, the game menu and the like come first. Afterward this opens again by itself.
        if (!open && !ClientRaces.choices().isEmpty() && minecraft.screen == null && (requested || ClientRaces.mustChoose())) {
            minecraft.setScreen(new RaceSelectionScreen());
        }
    }

    private static boolean hasRace() {
        return Minecraft.getInstance().player != null && ClientRaces.resolveOwn(Minecraft.getInstance().player) != null;
    }

    private List<RaceElement> elements() {
        ClientRaces.Choice choice = this.choice();
        ActiveRace race = choice == null || this.minecraft.player == null ? null : ClientRaces.resolve(this.minecraft.player.registryAccess(), choice.id(), 0, "");
        return race == null ? List.of() : race.race().elements();
    }

    private String elementKind() {
        ActiveRace race = this.shown();
        return race == null ? "element" : race.race().elementKind();
    }

    /** The name of the chosen variant, or empty. */
    private String element() {
        return this.choosingElement && this.selectedElement < this.elements().size() ? this.elements().get(this.selectedElement).name() : "";
    }

    private List<ClientRaces.Choice> choices() {
        return ClientRaces.choices();
    }

    private ClientRaces.@Nullable Choice choice() {
        return this.selected < this.choices().size() ? this.choices().get(this.selected) : null;
    }

    /** Everyone starts as the first form. The others have to be earned. */
    private @Nullable ActiveRace shown() {
        ClientRaces.Choice choice = this.choice();
        return choice == null || this.minecraft.player == null ? null : ClientRaces.resolve(this.minecraft.player.registryAccess(), choice.id(), 0, this.element());
    }

    @Override
    protected void init() {
        this.left = (this.width - WIDTH) / 2;
        this.top = (this.height - HEIGHT) / 2;
        this.details = new RaceDetails(this.font, this.left + DETAILS_X, this.top + LIST_Y, WIDTH - DETAILS_X - 8, HEIGHT - LIST_Y - 32);
        this.chooseButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.race.choose"), button -> this.next())
            .bounds(this.left + DETAILS_X, this.top + HEIGHT - 27, WIDTH - DETAILS_X - 8, 20).build());
        this.yesButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.race.confirm.yes"), button -> this.confirm())
            .bounds(this.left + WIDTH / 2 - 92, this.top + 132, 88, 20).build());
        this.noButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.race.confirm.no"), button -> this.setConfirming(false))
            .bounds(this.left + WIDTH / 2 + 4, this.top + 132, 88, 20).build());
        this.backButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.race.back"), button -> this.chooseElement(false))
            .bounds(this.left + LIST_X + 4, this.top + LIST_Y + ROWS * ROW - 19, LIST_WIDTH - 8, 20).build());
        this.setConfirming(this.confirming);
        this.select(this.selected);
    }

    /** Asks for the variant first if there are some. */
    private void next() {
        if (!this.choosingElement && !this.elements().isEmpty()) {
            this.chooseElement(true);
        } else {
            this.setConfirming(true);
        }
    }

    private void chooseElement(boolean now) {
        this.choosingElement = now;
        this.selectedElement = 0;
        this.setConfirming(false);
        this.showSelected();
    }

    private void setConfirming(boolean now) {
        this.confirming = now;
        this.yesButton.visible = now;
        this.noButton.visible = now;
        this.chooseButton.visible = !now;
        this.chooseButton.setMessage(Component.translatable(this.choosingElement ? "gui.relicbound.race." + this.elementKind() + ".choose" : "gui.relicbound.race.choose"));
        this.backButton.visible = !now && this.choosingElement && !hasRace();
    }

    private void select(int index) {
        this.selected = Math.clamp(index, 0, Math.max(0, this.choices().size() - 1));
        this.firstRow = Math.clamp(this.firstRow, Math.max(0, this.selected - ROWS + 1), this.selected);
        if (this.choice() != null) {
            lastSelected = this.choice().id().toString();
        }
        this.showSelected();
    }

    private void showSelected() {
        this.details.toTop();
        ActiveRace race = this.shown();
        ClientRaces.setPreview(race);
        if (race != null) {
            this.details.show(race, ClientProgress.get().level(), true);
        }
    }

    private void confirm() {
        ClientRaces.Choice choice = this.choice();
        if (choice != null && choice.available()) {
            ModNetwork.sendToServer(new RaceActionPacket(RaceActionPacket.Action.CHOOSE, choice.id().toString(), this.element()));
        }
        this.setConfirming(false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return !ClientRaces.mustChoose();
    }

    @Override
    public void removed() {
        super.removed();
        ClientRaces.setPreview(null);
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        PanelStyle.panel(graphics, this.left, this.top, WIDTH, HEIGHT);
        graphics.drawString(this.font, this.choosingElement ? Component.translatable("gui.relicbound.race." + this.elementKind() + ".select") : this.title, this.left + LIST_X, this.top + 7, PanelStyle.TEXT, false);
        Component hint = Component.translatable("gui.relicbound.race.permanent");
        graphics.drawString(this.font, hint, this.left + WIDTH - 8 - this.font.width(hint), this.top + 7, PanelStyle.TEXT_DIM, false);
        if (this.choosingElement) {
            this.renderElements(graphics, mouseX, mouseY);
        } else {
            this.renderList(graphics, mouseX, mouseY);
        }
        ActiveRace race = this.shown();
        if (race != null) {
            this.renderPreview(graphics, race, mouseX, mouseY);
            this.details.render(graphics, race.race().color());
        }
    }

    private void renderElements(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = this.left + LIST_X;
        int y = this.top + LIST_Y;
        PanelStyle.inset(graphics, x, y, LIST_WIDTH, ROWS * ROW + 5);
        for (int index = 0; index < this.elements().size(); index++) {
            RaceElement element = this.elements().get(index);
            int rowTop = y + 2 + index * ROW;
            boolean hovered = !this.confirming && this.rowAt(mouseX, mouseY) == index;
            graphics.fill(x + 2, rowTop, x + LIST_WIDTH - 2, rowTop + ROW - 1, index == this.selectedElement ? 0xFF3A3357 : hovered ? 0xFF323A4C : 0xFF232834);
            if (index == this.selectedElement) {
                graphics.renderOutline(x + 2, rowTop, LIST_WIDTH - 4, ROW - 1, ARGB.opaque(element.color()));
            }
            graphics.renderFakeItem(new ItemStack(element.icon()), x + 4, rowTop + 2);
            graphics.drawString(this.font, element.displayName(), x + 23, rowTop + 6, ARGB.opaque(element.color()), false);
        }
    }

    private void renderList(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = this.left + LIST_X;
        int y = this.top + LIST_Y;
        PanelStyle.inset(graphics, x, y, LIST_WIDTH, ROWS * ROW + 5);
        for (int row = 0; row < ROWS && this.firstRow + row < this.choices().size(); row++) {
            int index = this.firstRow + row;
            ClientRaces.Choice choice = this.choices().get(index);
            ActiveRace race = ClientRaces.resolve(this.minecraft.player.registryAccess(), choice.id(), 0, "");
            if (race == null) {
                continue;
            }
            int rowTop = y + 2 + row * ROW;
            boolean hovered = !this.confirming && this.rowAt(mouseX, mouseY) == index;
            graphics.fill(x + 2, rowTop, x + LIST_WIDTH - 6, rowTop + ROW - 1, index == this.selected ? 0xFF3A3357 : hovered ? 0xFF323A4C : 0xFF232834);
            if (index == this.selected) {
                graphics.renderOutline(x + 2, rowTop, LIST_WIDTH - 8, ROW - 1, PanelStyle.HIGHLIGHT);
            }
            graphics.renderFakeItem(new ItemStack(race.race().icon()), x + 4, rowTop + 2);
            graphics.drawString(this.font, Race.name(choice.id()), x + 23, rowTop + 2, choice.available() ? ARGB.opaque(race.race().color()) : PanelStyle.TEXT_DIM, false);
            Component below = choice.available() ? race.race().rarity().displayName() : Component.translatable("gui.relicbound.race.locked");
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + 23, rowTop + 12);
            graphics.pose().scale(0.75F, 0.75F);
            graphics.drawString(this.font, below, 0, 0, choice.available() ? ARGB.opaque(race.race().rarity().color()) : PanelStyle.BAD, false);
            graphics.pose().popMatrix();
        }
        int hidden = this.choices().size() - ROWS;
        if (hidden > 0) {
            int track = ROWS * ROW + 3;
            int bar = track * ROWS / this.choices().size();
            int barTop = y + 1 + (track - bar) * this.firstRow / hidden;
            graphics.fill(x + LIST_WIDTH - 4, y + 1, x + LIST_WIDTH - 1, y + 1 + track, PanelStyle.DARK);
            graphics.fill(x + LIST_WIDTH - 4, barTop, x + LIST_WIDTH - 1, barTop + bar, PanelStyle.LIGHT);
        }
    }

    private void renderPreview(GuiGraphics graphics, ActiveRace race, int mouseX, int mouseY) {
        int x = this.left + PREVIEW_X;
        int y = this.top + LIST_Y;
        PanelStyle.inset(graphics, x, y, PREVIEW_WIDTH, PREVIEW_HEIGHT);
        graphics.fillGradient(x + 1, y + 1, x + PREVIEW_WIDTH - 1, y + PREVIEW_HEIGHT - 1, 0x00000000, ARGB.color(70, race.race().color()));
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 1, y + 1, x + PREVIEW_WIDTH - 1, y + PREVIEW_HEIGHT - 1, 42, 0.0625F, mouseX, mouseY, this.minecraft.player);
        int middle = x + PREVIEW_WIDTH / 2;
        this.fitted(graphics, race.name(), middle, y + 117, PREVIEW_WIDTH, ARGB.opaque(race.race().color()));
        Component rarity = race.race().rarity().displayName();
        graphics.drawCenteredString(this.font, rarity, middle, y + 132, ARGB.opaque(race.race().rarity().color()));

        ClientRaces.Choice choice = this.choice();
        int line = y + 145;
        if (choice != null && !choice.available()) {
            graphics.drawCenteredString(this.font, Component.translatable("gui.relicbound.race.locked"), middle, line, PanelStyle.BAD);
            line += 11;
            for (Requirements.Status status : choice.unlock()) {
                for (FormattedCharSequence part : this.font.split(status.text(), PREVIEW_WIDTH)) {
                    graphics.drawString(this.font, part, middle - this.font.width(part) / 2, line, status.isMet() ? PanelStyle.GOOD : PanelStyle.TEXT_DIM, false);
                    line += 9;
                }
            }
        }
    }

    /** Long names are made smaller until they fit. */
    private void fitted(GuiGraphics graphics, Component text, int middle, int y, int width, int color) {
        float scale = Math.min(1.0F, (float) width / this.font.width(text));
        graphics.pose().pushMatrix();
        graphics.pose().translate(middle, y + 4.0F * (1.0F - scale));
        graphics.pose().scale(scale, scale);
        graphics.drawString(this.font, text, -this.font.width(text) / 2, 0, color, true);
        graphics.pose().popMatrix();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ClientRaces.Choice choice = this.choice();
        this.chooseButton.active = choice != null && choice.available();
        if (this.confirming) {
            this.renderConfirmation(graphics, mouseX, mouseY, partialTick);
            return;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderConfirmation(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.nextStratum();
        graphics.fill(this.left + 1, this.top + 1, this.left + WIDTH - 1, this.top + HEIGHT - 1, 0xB0101218);
        int x = this.left + WIDTH / 2 - 104;
        PanelStyle.panel(graphics, x, this.top + 62, 208, 98);
        ActiveRace race = this.shown();
        if (race != null) {
            graphics.drawCenteredString(this.font, Component.translatable("gui.relicbound.race.confirm", race.name().withColor(race.race().color())), this.left + WIDTH / 2, this.top + 72, PanelStyle.TEXT);
            int y = this.top + 88;
            for (FormattedCharSequence line : this.font.split(Component.translatable(race.element() == null ? "gui.relicbound.race.confirm.warning" : "gui.relicbound.race.confirm.warning." + this.elementKind()), 190)) {
                graphics.drawString(this.font, line, this.left + WIDTH / 2 - this.font.width(line) / 2, y, PanelStyle.TEXT_DIM, false);
                y += 10;
            }
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    // --- Input -----------------------------------------------------------------------------------------------------

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - this.left - LIST_X - 2;
        double y = mouseY - this.top - LIST_Y - 2;
        int index = (this.choosingElement ? 0 : this.firstRow) + (int) (y / ROW);
        int size = this.choosingElement ? this.elements().size() : this.choices().size();
        return x >= 0 && x < LIST_WIDTH - 8 && y >= 0 && y < ROWS * ROW && index < size ? index : -1;
    }

    private void selectRow(int row) {
        if (this.choosingElement) {
            this.selectedElement = Math.clamp(row, 0, this.elements().size() - 1);
            this.showSelected();
        } else {
            this.select(row);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick) || this.confirming) {
            return true;
        }
        int row = this.rowAt(event.x(), event.y());
        if (row >= 0) {
            this.selectRow(row);
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.confirming) {
            return true;
        }
        if (this.details.contains(mouseX, mouseY)) {
            this.details.scrollBy(scrollY);
        } else if (!this.choosingElement) {
            this.firstRow = Math.clamp(this.firstRow - (int) Math.signum(scrollY), 0, Math.max(0, this.choices().size() - ROWS));
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            if (this.confirming) {
                this.setConfirming(false);
                return true;
            }
            if (this.choosingElement && !hasRace()) {
                this.chooseElement(false);
                return true;
            }
            if (ClientRaces.mustChoose()) {
                this.minecraft.setScreen(new PauseScreen(true));
                return true;
            }
        }
        if (!this.confirming && (event.isUp() || event.isDown())) {
            this.selectRow((this.choosingElement ? this.selectedElement : this.selected) + (event.isUp() ? -1 : 1));
            return true;
        }
        return super.keyPressed(event);
    }
}
