package com.relicbound.client.screen;

import com.relicbound.affix.AffixRoll;
import com.relicbound.armor.MaterialCost;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.ArtifactState;
import com.relicbound.menu.CursedAltarMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** The cursed altar: the artifact on the left, what it could become on the right. {@link CursedAltarMenu} makes the changes. */
public final class CursedAltarScreen extends AbstractContainerScreen<CursedAltarMenu> {
    private static final int DETAILS_X = 54;
    private static final int DETAILS_Y = 18;
    private static final int DETAILS_WIDTH = 138;
    private static final int DETAILS_HEIGHT = 58;
    private static final int COST_Y = 80;
    private static final int BUTTONS_Y = 98;

    private Button empowerButton;
    private Button temperButton;
    private Button breakButton;

    public CursedAltarScreen(CursedAltarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 210;
        this.inventoryLabelX = CursedAltarMenu.INVENTORY_X;
        this.inventoryLabelY = CursedAltarMenu.INVENTORY_Y - 10;
    }

    @Override
    protected void init() {
        super.init();
        this.empowerButton = this.addButton("empower", CursedAltarMenu.EMPOWER, 8);
        this.temperButton = this.addButton("temper", CursedAltarMenu.TEMPER, 70);
        this.breakButton = this.addButton("break", CursedAltarMenu.BREAK_DOWN, 132);
    }

    private Button addButton(String name, int id, int x) {
        return this.addRenderableWidget(Button.builder(Component.translatable("gui.relicbound.altar." + name),
            button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id)).bounds(this.leftPos + x, this.topPos + BUTTONS_Y, 60, 18).build(RelicButton::new));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        PanelStyle.panel(graphics, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        PanelStyle.header(graphics, this.leftPos, this.topPos, this.imageWidth);
        for (Slot slot : this.menu.slots) {
            if (slot.index > 0) {
                PanelStyle.slot(graphics, this.leftPos + slot.x, this.topPos + slot.y);
            }
        }
        int frame = this.menu.artifact().getItem() instanceof ArtifactItem item ? ARGB.opaque(item.artifact().color()) : PanelStyle.HIGHLIGHT;
        PanelStyle.socket(graphics, this.leftPos + CursedAltarMenu.ARTIFACT_X, this.topPos + CursedAltarMenu.ARTIFACT_Y, frame);
        PanelStyle.inset(graphics, this.leftPos + DETAILS_X, this.topPos + DETAILS_Y, DETAILS_WIDTH, DETAILS_HEIGHT);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        PanelStyle.title(graphics, this.font, this.title, 8, 4);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, PanelStyle.TEXT_DIM, false);
        if (!(this.menu.artifact().getItem() instanceof ArtifactItem)) {
            this.paragraph(graphics, Component.translatable("gui.relicbound.altar.empty"), DETAILS_Y + 5, PanelStyle.TEXT_DIM);
            return;
        }
        ArtifactState state = ArtifactItem.state(this.menu.artifact());
        int y = DETAILS_Y + 5;
        this.line(graphics, Component.translatable("gui.relicbound.altar.level", state.level()), y, PanelStyle.TEXT);
        this.line(graphics, Component.translatable("gui.relicbound.altar.power", Math.round(state.power() * 100.0F)), y + 11, PanelStyle.GOOD);
        this.line(graphics, Component.translatable("gui.relicbound.altar.curse", Math.round(state.curse() * 100.0F)), y + 22, PanelStyle.BAD);
        this.renderPips(graphics, state);
        if (state.upgrades() >= ArtifactState.MAX_UPGRADES) {
            this.line(graphics, Component.translatable("gui.relicbound.altar.done"), y + 38, PanelStyle.HIGHLIGHT);
        } else if (!state.canUpgrade()) {
            this.line(graphics, Component.translatable("gui.relicbound.altar.needs_level", state.nextUpgradeLevel()), y + 38, PanelStyle.BAD);
        } else {
            this.line(graphics, Component.translatable("gui.relicbound.altar.choose"), y + 38, PanelStyle.HIGHLIGHT);
        }
        int x = 8;
        for (MaterialCost cost : CursedAltarMenu.cost(state)) {
            int owned = cost.countIn(this.minecraft.player);
            graphics.renderFakeItem(new ItemStack(cost.item().get()), x, COST_Y);
            graphics.drawString(this.font, owned + "/" + cost.count(), x + 19, COST_Y + 5, owned >= cost.count() ? PanelStyle.GOOD : PanelStyle.BAD, false);
            x += 62;
        }
    }

    /** One mark per upgrade: gold for power, blue for a weaker curse. */
    private void renderPips(GuiGraphics graphics, ArtifactState state) {
        for (int pip = 0; pip < ArtifactState.MAX_UPGRADES; pip++) {
            int color = pip < state.empowered() ? PanelStyle.GOLD : pip < state.upgrades() ? 0xFF6FC8FF : PanelStyle.LOCKED;
            int x = CursedAltarMenu.ARTIFACT_X - 3 + pip * 8;
            graphics.fill(x, CursedAltarMenu.ARTIFACT_Y + 26, x + 6, CursedAltarMenu.ARTIFACT_Y + 32, PanelStyle.DARK);
            graphics.fill(x + 1, CursedAltarMenu.ARTIFACT_Y + 27, x + 5, CursedAltarMenu.ARTIFACT_Y + 31, color);
        }
    }

    private void line(GuiGraphics graphics, Component text, int y, int color) {
        graphics.drawString(this.font, text, DETAILS_X + 6, y, color, false);
    }

    private void paragraph(GuiGraphics graphics, Component text, int y, int color) {
        for (FormattedCharSequence part : this.font.split(text, DETAILS_WIDTH - 12)) {
            graphics.drawString(this.font, part, DETAILS_X + 6, y, color, false);
            y += 10;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ItemStack stack = this.menu.artifact();
        ArtifactState state = stack.getItem() instanceof ArtifactItem ? ArtifactItem.state(stack) : null;
        boolean canUpgrade = state != null && state.canUpgrade() && MaterialCost.canPay(this.minecraft.player, CursedAltarMenu.cost(state));
        this.empowerButton.active = canUpgrade;
        this.temperButton.active = canUpgrade;
        this.breakButton.active = state != null;
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (state != null) {
            this.renderPreview(graphics, mouseX, mouseY, ((ArtifactItem) stack.getItem()), state);
        }
    }

    /** Shows what a button would do. */
    private void renderPreview(GuiGraphics graphics, int mouseX, int mouseY, ArtifactItem item, ArtifactState state) {
        List<Component> lines = new ArrayList<>();
        if (this.breakButton.isHovered()) {
            lines.add(Component.translatable("gui.relicbound.altar.break.hint", CursedAltarMenu.salvage(state)).withStyle(ChatFormatting.RED));
        } else if (state.upgrades() < ArtifactState.MAX_UPGRADES && this.empowerButton.isHovered()) {
            lines.add(Component.translatable("gui.relicbound.altar.empower.hint").withStyle(ChatFormatting.GOLD));
            for (AffixRoll roll : item.artifact().powers(state.withUpgrade(true))) {
                lines.add(Component.literal("◆ ").append(roll.affix().describe(roll.value())).withStyle(ChatFormatting.DARK_AQUA));
            }
        } else if (state.upgrades() < ArtifactState.MAX_UPGRADES && this.temperButton.isHovered()) {
            lines.add(Component.translatable("gui.relicbound.altar.temper.hint").withStyle(ChatFormatting.AQUA));
            for (AffixRoll roll : item.artifact().curses(state.withUpgrade(false))) {
                lines.add(Component.literal("◆ ").append(roll.affix().describe(roll.value())).withStyle(ChatFormatting.RED));
            }
        }
        if (!lines.isEmpty()) {
            graphics.setTooltipForNextFrame(this.font, lines.stream().flatMap(line -> this.font.split(line, 200).stream()).toList(), mouseX, mouseY);
        }
    }
}
