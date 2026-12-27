package com.relicbound.client.screen;

import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.ArtifactPouch;
import com.relicbound.artifact.ArtifactState;
import com.relicbound.artifact.Artifacts;
import com.relicbound.client.ModKeys;
import com.relicbound.menu.ArtifactMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The artifact inventory: worn artifacts at the top, the pouch in the middle, and the player's items below. */
public final class ArtifactScreen extends AbstractContainerScreen<ArtifactMenu> {
    public ArtifactScreen(ArtifactMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 204;
        this.inventoryLabelY = ArtifactMenu.INVENTORY_Y - 11;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        PanelStyle.panel(graphics, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        PanelStyle.header(graphics, this.leftPos, this.topPos, this.imageWidth);
        for (Slot slot : this.menu.slots) {
            int x = this.leftPos + slot.x;
            int y = this.topPos + slot.y;
            if (slot.index >= Artifacts.SLOTS) {
                PanelStyle.slot(graphics, x, y);
                continue;
            }
            boolean open = Artifacts.isSlotOpen(this.minecraft.player, slot.index);
            int frame = !open ? PanelStyle.LOCKED : slot.getItem().getItem() instanceof ArtifactItem item ? ARGB.opaque(item.artifact().color()) : PanelStyle.HIGHLIGHT;
            PanelStyle.socket(graphics, x, y, frame);
            if (!open) {
                graphics.fill(x + 4, y + 7, x + 12, y + 14, 0xFF8A6A38);
                graphics.fill(x + 7, y + 9, x + 9, y + 12, PanelStyle.DARK);
                graphics.renderOutline(x + 5, y + 2, 6, 6, 0xFF8A6A38);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        PanelStyle.title(graphics, this.font, this.title, 8, 4);
        graphics.drawString(this.font, Component.translatable("gui.relicbound.artifacts.pouch"), 8, ArtifactMenu.POUCH_Y - 10, PanelStyle.TEXT_DIM, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, PanelStyle.TEXT_DIM, false);
        for (int slot = 0; slot < Artifacts.SLOTS; slot++) {
            int middle = ArtifactMenu.WORN_X + slot * ArtifactMenu.WORN_DISTANCE + 8;
            boolean open = Artifacts.isSlotOpen(this.minecraft.player, slot);
            ItemStack stack = this.menu.slots.get(slot).getItem();
            Component below = open ? ModKeys.artifactKey(slot).getTranslatedKeyMessage() : Component.translatable("gui.relicbound.gate.level", Artifacts.slotLevel(slot));
            if (open && stack.getItem() instanceof ArtifactItem) {
                ArtifactState state = ArtifactItem.state(stack);
                PanelStyle.bar(graphics, middle - 14, ArtifactMenu.WORN_Y + 22, 28, 4, state.isMaxLevel() ? 1.0F : (float) state.xp() / ArtifactState.xpForNext(state.level()), 0xA06CF0);
            }
            graphics.drawString(this.font, below, middle - this.font.width(below) / 2, ArtifactMenu.WORN_Y + 27, open ? PanelStyle.TEXT : PanelStyle.BAD, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (this.hoveredSlot != null && this.hoveredSlot.index < ArtifactPouch.SIZE && !this.hoveredSlot.hasItem() && this.menu.getCarried().isEmpty()
            && this.hoveredSlot.index < Artifacts.SLOTS) {
            boolean open = Artifacts.isSlotOpen(this.minecraft.player, this.hoveredSlot.index);
            graphics.setTooltipForNextFrame(this.font, open ? Component.translatable("gui.relicbound.artifacts.empty_slot")
                : Component.translatable("gui.relicbound.artifacts.locked_slot", Artifacts.slotLevel(this.hoveredSlot.index)), mouseX, mouseY);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // The key that opens the screen also closes it.
        if (ModKeys.ARTIFACTS.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
