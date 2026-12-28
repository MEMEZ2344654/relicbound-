package com.relicbound.client.screen;

import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorDesign;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorSet;
import com.relicbound.armor.ArmorSets;
import com.relicbound.armor.ArmorUpgrades;
import com.relicbound.armor.Emblem;
import com.relicbound.armor.MaterialCost;
import com.relicbound.entity.ArmorDisplay;
import com.relicbound.entity.ModEntities;
import com.relicbound.item.ArmorBoxItem;
import com.relicbound.item.ModItems;
import com.relicbound.menu.ArmorBenchMenu;
import com.relicbound.network.ArmorBenchPacket;
import com.relicbound.network.ArmorBenchPacket.Action;
import com.relicbound.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.ArmorType;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The armor bench screen: sets on the left, a live preview in the middle, and the emblem editor with both colors on the
 * right. It only shows and asks; the server makes every decision in {@link ArmorBenchMenu}.
 */
public final class ArmorBenchScreen extends AbstractContainerScreen<ArmorBenchMenu> {
    /** An area of the screen, relative to its top left corner. */
    private record Area(int x, int y, int width, int height) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
        }
    }

    private static final Area SETS = new Area(9, 19, 52, 95);
    private static final int SET_HEIGHT = 19;
    private static final int VISIBLE_SETS = SETS.height / SET_HEIGHT;
    /** Leaves room for the scroll bar. */
    private static final int SET_WIDTH = SETS.width - 3;
    private static final Area PREVIEW = new Area(68, 18, 58, 98);
    private static final Area EMBLEM = new Area(135, 30, 48, 48);
    private static final int EMBLEM_CELL = EMBLEM.width / Emblem.SIZE;
    private static final Area PRESETS = new Area(189, 30, 56, 48);
    private static final int PRESET_COLUMNS = 4;
    private static final int PRESET_WIDTH = 14;
    private static final int PRESET_HEIGHT = 12;
    private static final int SWATCH = 7;
    private static final Area MAIN_COLORS = new Area(134, 90, SWATCH * 16, SWATCH);
    private static final Area ACCENT_COLORS = new Area(134, 107, SWATCH * 16, SWATCH);

    private int selectedSet;
    private int firstSet;
    private int mainColor;
    private int accentColor;
    private long emblem;

    private ItemStack shownWorkItem = ItemStack.EMPTY;
    private ArmorDisplay mannequin;
    private boolean previewOutdated = true;
    private float previewAngle = 200.0F;
    private boolean draggingPreview;
    private boolean drawingEmblem;
    private boolean drawingValue;

    private Button craftButton;
    private Button upgradeButton;
    private Button applyButton;

    public ArmorBenchScreen(ArmorBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
        this.inventoryLabelX = ArmorBenchMenu.INVENTORY_X;
        this.inventoryLabelY = ArmorBenchMenu.INVENTORY_Y - 11;
        this.selectSet(0);
    }

    @Override
    protected void init() {
        super.init();
        this.craftButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.armor_bench.craft"),
            button -> this.send(Action.CRAFT)).bounds(this.leftPos + 178, this.topPos + 122, 69, 18).build(RelicButton::new));
        this.upgradeButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.armor_bench.upgrade"),
            button -> this.send(Action.UPGRADE)).bounds(this.leftPos + 142, this.topPos + 122, 54, 18).build(RelicButton::new));
        this.applyButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.armor_bench.apply"),
            button -> this.send(Action.CUSTOMIZE)).bounds(this.leftPos + 198, this.topPos + 122, 49, 18).build(RelicButton::new));
        this.updateButtons();
    }

    private void send(Action action) {
        ModNetwork.sendToServer(new ArmorBenchPacket(this.menu.containerId, action, this.selectedSet, this.mainColor, this.accentColor, this.emblem));
    }

    private void selectSet(int index) {
        ArmorSet set = ArmorSets.ALL.get(index);
        this.selectedSet = index;
        this.scrollTo(this.selectedSet);
        this.loadDesign(set.defaultMainColor(), set.defaultDesign());
    }

    private void loadDesign(int main, ArmorDesign design) {
        this.mainColor = main & 0xFFFFFF;
        this.accentColor = design.accentColor();
        this.emblem = design.emblem();
        this.previewOutdated = true;
    }

    private List<ItemStack> workPieces() {
        return ArmorBenchMenu.relicPieces(this.menu.workItem());
    }

    private boolean isCrafting() {
        return this.menu.workItem().isEmpty();
    }

    private List<MaterialCost> currentCost() {
        return this.isCrafting()
            ? ArmorSets.ALL.get(this.selectedSet).cost()
            : ArmorUpgrades.cost(this.menu.piecesToUpgrade(this.workPieces()));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ItemStack work = this.menu.workItem();
        if (!ItemStack.matches(work, this.shownWorkItem)) {
            this.shownWorkItem = work.copy();
            this.previewOutdated = true;
            List<ItemStack> pieces = this.workPieces();
            if (!pieces.isEmpty()) {
                ItemStack piece = pieces.getFirst();
                this.selectedSet = ArmorSets.ALL.indexOf(((ArmorPieceItem) piece.getItem()).set());
                this.scrollTo(this.selectedSet);
                this.loadDesign(DyedItemColor.getOrDefault(piece, this.mainColor), ArmorPieceItem.design(piece));
            }
        }
        this.updateButtons();
    }

    private void updateButtons() {
        boolean crafting = this.isCrafting();
        List<MaterialCost> cost = this.currentCost();
        boolean affordable = MaterialCost.canPay(this.minecraft.player, cost);
        this.craftButton.visible = crafting;
        this.craftButton.active = affordable && this.menu.isUnlocked(this.selectedSet);
        this.upgradeButton.visible = !crafting;
        this.upgradeButton.active = affordable && !cost.isEmpty();
        this.applyButton.visible = !crafting;
        this.applyButton.active = !crafting && this.workPieces().stream().anyMatch(piece ->
            (DyedItemColor.getOrDefault(piece, 0) & 0xFFFFFF) != this.mainColor
                || !ArmorPieceItem.design(piece).equals(new ArmorDesign(this.accentColor, this.emblem)));
    }

    // --- Drawing ---------------------------------------------------------------------------------------------------

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        this.renderHints(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        PanelStyle.panel(graphics, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        PanelStyle.header(graphics, this.leftPos, this.topPos, this.imageWidth);
        PanelStyle.inset(graphics, this.leftPos + SETS.x - 2, this.topPos + SETS.y - 2, SETS.width + 4, SETS.height + 3);
        PanelStyle.stage(graphics, this.leftPos + PREVIEW.x - 1, this.topPos + PREVIEW.y - 1, PREVIEW.width + 2, PREVIEW.height + 2, ArmorSets.ALL.get(this.selectedSet).defaultMainColor());
        for (Slot slot : this.menu.slots) {
            PanelStyle.slot(graphics, this.leftPos + slot.x, this.topPos + slot.y);
        }
        this.renderPreview(graphics);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = mouseX - this.leftPos;
        int y = mouseY - this.topPos;
        PanelStyle.title(graphics, this.font, this.title, 8, 4);
        Component setName = ArmorSets.ALL.get(this.selectedSet).displayName();
        graphics.drawString(this.font, setName, 247 - this.font.width(setName), 4, PanelStyle.HIGHLIGHT, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, PanelStyle.TEXT_DIM, false);

        this.renderSets(graphics, x, y);
        this.renderEmblemEditor(graphics, x, y);
        graphics.drawString(this.font, Component.translatable("gui.relicbound.armor_bench.main_color"), 134, 81, PanelStyle.TEXT_DIM, false);
        renderColors(graphics, MAIN_COLORS, this.mainColor, x, y);
        graphics.drawString(this.font, Component.translatable("gui.relicbound.armor_bench.accent_color"), 134, 98, PanelStyle.TEXT_DIM, false);
        renderColors(graphics, ACCENT_COLORS, this.accentColor, x, y);
        this.renderCost(graphics);
    }

    private void renderSets(GuiGraphics graphics, int mouseX, int mouseY) {
        for (int index = this.firstSet; index < Math.min(this.firstSet + VISIBLE_SETS, ArmorSets.ALL.size()); index++) {
            ArmorSet set = ArmorSets.ALL.get(index);
            int top = SETS.y + (index - this.firstSet) * SET_HEIGHT;
            boolean unlocked = this.menu.isUnlocked(index);
            boolean usable = this.isCrafting() || index == this.selectedSet;
            boolean hovered = this.isCrafting() && index == this.setAt(mouseX, mouseY);
            PanelStyle.row(graphics, SETS.x, top, SET_WIDTH, SET_HEIGHT - 1, index == this.selectedSet, hovered, PanelStyle.HIGHLIGHT);
            graphics.renderFakeItem(new ItemStack(ModItems.armorPiece(set, ArmorType.HELMET)), SETS.x + 1, top + 1);
            graphics.renderFakeItem(new ItemStack(ModItems.armorPiece(set, ArmorType.CHESTPLATE)), SETS.x + 16, top + 1);
            graphics.blit(RenderPipelines.GUI_TEXTURED, AbilityOverlay.icon(set.ability()), SETS.x + 32, top + 1, 0, 0, 16, 16, 16, 16);
            if (!unlocked || !usable) {
                graphics.fill(SETS.x + 1, top + 1, SETS.x + SET_WIDTH - 1, top + SET_HEIGHT - 2, 0xB0130F1C);
            }
            if (!unlocked) {
                graphics.drawCenteredString(this.font, Component.translatable("gui.relicbound.armor_bench.locked"), SETS.x + SET_WIDTH / 2, top + 5, PanelStyle.BAD);
            }
        }
        int bar = SETS.height * VISIBLE_SETS / ArmorSets.ALL.size();
        int barTop = SETS.y + SETS.height * this.firstSet / ArmorSets.ALL.size();
        PanelStyle.scrollbar(graphics, SETS.x + SETS.width - 2, SETS.y, SETS.height - 1, barTop, bar - 1, 0xC79A4E);
    }

    /** Scrolls until a set can be seen. */
    private void scrollTo(int set) {
        this.scrollSets(set < this.firstSet ? set - this.firstSet : Math.max(0, set - this.firstSet - VISIBLE_SETS + 1));
    }

    private void scrollSets(int rows) {
        this.firstSet = Math.clamp(this.firstSet + rows, 0, Math.max(0, ArmorSets.ALL.size() - VISIBLE_SETS));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (SETS.contains(mouseX - this.leftPos, mouseY - this.topPos)) {
            this.scrollSets(-(int) Math.signum(scrollY));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void renderEmblemEditor(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, Component.translatable("gui.relicbound.armor_bench.emblem"), 134, 20, PanelStyle.TEXT_DIM, false);
        int on = ARGB.opaque(this.accentColor);
        int off = ARGB.opaque(ARGB.scaleRGB(this.mainColor, 0.45F));
        for (int y = 0; y < Emblem.SIZE; y++) {
            for (int x = 0; x < Emblem.SIZE; x++) {
                int left = EMBLEM.x + x * EMBLEM_CELL;
                int top = EMBLEM.y + y * EMBLEM_CELL;
                graphics.fill(left, top, left + EMBLEM_CELL - 1, top + EMBLEM_CELL - 1, Emblem.isSet(this.emblem, x, y) ? on : off);
            }
        }
        graphics.renderOutline(EMBLEM.x - 1, EMBLEM.y - 1, EMBLEM.width + 1, EMBLEM.height + 1, 0xFFA97B35);
        for (int index = 0; index < Emblem.PRESETS.size(); index++) {
            long preset = Emblem.PRESETS.get(index);
            int left = PRESETS.x + index % PRESET_COLUMNS * PRESET_WIDTH;
            int top = PRESETS.y + index / PRESET_COLUMNS * PRESET_HEIGHT;
            boolean hovered = new Area(left, top, PRESET_WIDTH, PRESET_HEIGHT).contains(mouseX, mouseY);
            graphics.fill(left, top, left + PRESET_WIDTH - 1, top + PRESET_HEIGHT - 1, hovered ? 0xFF54477A : 0xFF241F31);
            if (preset == this.emblem) {
                graphics.renderOutline(left, top, PRESET_WIDTH - 1, PRESET_HEIGHT - 1, PanelStyle.HIGHLIGHT);
            }
            for (int y = 0; y < Emblem.SIZE; y++) {
                for (int x = 0; x < Emblem.SIZE; x++) {
                    if (preset == Emblem.EMPTY ? x == y || x == Emblem.SIZE - 1 - y : Emblem.isSet(preset, x, y)) {
                        graphics.fill(left + 2 + x, top + 2 + y, left + 3 + x, top + 3 + y, preset == Emblem.EMPTY ? PanelStyle.BAD : PanelStyle.TEXT);
                    }
                }
            }
        }
    }

    private static void renderColors(GuiGraphics graphics, Area area, int selected, int mouseX, int mouseY) {
        int hovered = area.contains(mouseX, mouseY) ? (mouseX - area.x) / SWATCH : -1;
        for (int index = 0; index < 16; index++) {
            int left = area.x + index * SWATCH;
            int color = colorAt(index);
            graphics.fill(left, area.y, left + SWATCH - 1, area.y + SWATCH - 1, ARGB.opaque(color));
            if (color == selected || index == hovered) {
                graphics.renderOutline(left - 1, area.y - 1, SWATCH + 1, SWATCH + 1, color == selected ? 0xFFFFFFFF : PanelStyle.HIGHLIGHT);
            }
        }
    }

    private void renderCost(GuiGraphics graphics) {
        List<MaterialCost> cost = this.currentCost();
        if (cost.isEmpty()) {
            Component message = Component.translatable(this.workPieces().isEmpty()
                ? "gui.relicbound.armor_bench.nothing_to_upgrade" : "gui.relicbound.armor_bench.max_level");
            graphics.drawString(this.font, message, 32, 127, PanelStyle.TEXT_DIM, false);
            return;
        }
        int x = 30;
        for (MaterialCost material : cost) {
            int owned = material.countIn(this.minecraft.player);
            boolean enough = this.minecraft.player.hasInfiniteMaterials() || owned >= material.count();
            graphics.renderFakeItem(new ItemStack(material.item().get()), x, 123);
            graphics.drawString(this.font, Math.min(owned, 999) + "/" + material.count(), x + 18, 127, enough ? PanelStyle.GOOD : PanelStyle.BAD, false);
            x += 56;
        }
    }

    private void renderPreview(GuiGraphics graphics) {
        if (this.mannequin == null) {
            this.mannequin = new ArmorDisplay(ModEntities.ARMOR_DISPLAY.get(), this.minecraft.level);
        }
        if (this.previewOutdated) {
            this.previewOutdated = false;
            this.mannequin.wear(this.previewPieces());
        }
        if (!this.draggingPreview) {
            this.previewAngle = this.previewAngle + this.minecraft.getDeltaTracker().getRealtimeDeltaTicks() * 1.2F;
        }

        EntityRenderState state = this.minecraft.getEntityRenderDispatcher().getRenderer(this.mannequin).createRenderState(this.mannequin, 1.0F);
        state.lightCoords = LightTexture.FULL_BRIGHT;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = this.previewAngle % 360.0F;
        }
        Quaternionf tilt = new Quaternionf().rotateX((float) Math.toRadians(8.0));
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        int left = this.leftPos + PREVIEW.x;
        int top = this.topPos + PREVIEW.y;
        graphics.submitEntityRenderState(state, 36.0F, new Vector3f(0.0F, state.boundingBoxHeight / 2.0F + 0.12F, 0.0F), rotation, tilt,
            left, top, left + PREVIEW.width, top + PREVIEW.height);
    }

    /** What the mannequin wears: the selected set or the pieces on the bench, in the colors being edited. */
    private List<ItemStack> previewPieces() {
        ArmorDesign design = new ArmorDesign(this.accentColor, this.emblem);
        if (this.isCrafting()) {
            return ArmorBoxItem.pieces(ArmorBoxItem.packNewSet(ArmorSets.ALL.get(this.selectedSet), this.mainColor, design));
        }
        List<ItemStack> worn = new ArrayList<>();
        List<ItemStack> pieces = this.workPieces();
        for (ArmorType type : ArmorSet.PIECES) {
            ItemStack shown = pieces.stream().filter(piece -> ((ArmorPieceItem) piece.getItem()).type() == type)
                .findFirst().map(ItemStack::copy).orElse(ItemStack.EMPTY);
            if (!shown.isEmpty()) {
                ArmorBoxItem.applyDesign(shown, this.mainColor, design);
            }
            worn.add(shown);
        }
        return worn;
    }

    private void renderHints(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = mouseX - this.leftPos;
        int y = mouseY - this.topPos;
        int set = this.setAt(x, y);
        List<Component> lines = new ArrayList<>();
        if (set >= 0) {
            lines.addAll(this.describeSet(set));
        } else if (EMBLEM.contains(x, y)) {
            lines.add(Component.translatable("gui.relicbound.armor_bench.emblem.hint"));
        } else if (this.upgradeButton.visible && this.upgradeButton.isHovered() && !this.currentCost().isEmpty()) {
            int level = ArmorUpgrades.level(this.menu.piecesToUpgrade(this.workPieces()).getFirst()) + 1;
            lines.add(Component.translatable("gui.relicbound.armor_bench.upgrade.hint", level, ArmorUpgrades.MAX_LEVEL));
        } else {
            this.materialAt(x, y).ifPresent(material -> lines.add(new ItemStack(material.item().get()).getHoverName()));
        }
        if (!lines.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, lines.stream().flatMap(line -> this.font.split(line, 200).stream()).toList(), mouseX, mouseY);
        }
    }

    private List<Component> describeSet(int index) {
        ArmorSet set = ArmorSets.ALL.get(index);
        List<Component> lines = new ArrayList<>();
        lines.add(set.displayName().withStyle(ChatFormatting.WHITE));
        if (!this.menu.isUnlocked(index)) {
            lines.add(set.unlockDescription().copy().withStyle(ChatFormatting.RED));
        }
        lines.add(Component.translatable("tooltip.relicbound.set_bonus").withStyle(ChatFormatting.GRAY));
        lines.add(set.bonusDescription().copy().withStyle(ChatFormatting.DARK_AQUA));
        lines.add(set.ability().displayName().copy().withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.add(set.ability().description().copy().withStyle(ChatFormatting.DARK_AQUA));
        return lines;
    }

    private Optional<MaterialCost> materialAt(int x, int y) {
        List<MaterialCost> cost = this.currentCost();
        for (int index = 0; index < cost.size(); index++) {
            if (new Area(30 + index * 56, 123, 16, 16).contains(x, y)) {
                return Optional.of(cost.get(index));
            }
        }
        return Optional.empty();
    }

    // --- Input -----------------------------------------------------------------------------------------------------

    private int setAt(double x, double y) {
        return SETS.contains(x, y) ? Math.min(this.firstSet + (int) (y - SETS.y) / SET_HEIGHT, ArmorSets.ALL.size() - 1) : -1;
    }

    private static int colorAt(int index) {
        return DyeColor.byId(index).getTextureDiffuseColor() & 0xFFFFFF;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() - this.leftPos;
        double y = event.y() - this.topPos;
        int set = this.setAt(x, y);
        if (set >= 0) {
            if (this.isCrafting()) {
                this.selectSet(set);
                this.click();
            }
            return true;
        }
        if (EMBLEM.contains(x, y)) {
            this.drawingEmblem = true;
            this.drawingValue = !Emblem.isSet(this.emblem, (int) (x - EMBLEM.x) / EMBLEM_CELL, (int) (y - EMBLEM.y) / EMBLEM_CELL);
            this.drawEmblemAt(x, y);
            return true;
        }
        if (PRESETS.contains(x, y)) {
            int preset = (int) (y - PRESETS.y) / PRESET_HEIGHT * PRESET_COLUMNS + (int) (x - PRESETS.x) / PRESET_WIDTH;
            if (preset < Emblem.PRESETS.size()) {
                this.emblem = Emblem.PRESETS.get(preset);
            }
            this.designChanged();
            return true;
        }
        if (MAIN_COLORS.contains(x, y)) {
            this.mainColor = colorAt((int) (x - MAIN_COLORS.x) / SWATCH);
            this.designChanged();
            return true;
        }
        if (ACCENT_COLORS.contains(x, y)) {
            this.accentColor = colorAt((int) (x - ACCENT_COLORS.x) / SWATCH);
            this.designChanged();
            return true;
        }
        if (PREVIEW.contains(x, y)) {
            this.draggingPreview = true;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.draggingPreview) {
            this.previewAngle -= (float) dragX * 3.0F;
            return true;
        }
        if (this.drawingEmblem) {
            this.drawEmblemAt(event.x() - this.leftPos, event.y() - this.topPos);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.draggingPreview = false;
        this.drawingEmblem = false;
        return super.mouseReleased(event);
    }

    private void drawEmblemAt(double x, double y) {
        if (EMBLEM.contains(x, y)) {
            this.emblem = Emblem.with(this.emblem, (int) (x - EMBLEM.x) / EMBLEM_CELL, (int) (y - EMBLEM.y) / EMBLEM_CELL, this.drawingValue);
            this.previewOutdated = true;
        }
    }

    private void designChanged() {
        this.previewOutdated = true;
        this.click();
    }

    private void click() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
