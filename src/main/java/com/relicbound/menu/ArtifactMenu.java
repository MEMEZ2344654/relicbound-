package com.relicbound.menu;

import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.ArtifactPouch;
import com.relicbound.artifact.Artifacts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The artifact inventory: three slots for worn artifacts and a pouch for the others. */
public final class ArtifactMenu extends AbstractContainerMenu {
    public static final int WORN_X = 35;
    public static final int WORN_Y = 26;
    public static final int WORN_DISTANCE = 45;
    public static final int POUCH_X = 35;
    public static final int POUCH_Y = 70;
    public static final int POUCH_COLUMNS = 6;
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 122;

    private final Container pouch;

    /** Client side. */
    public ArtifactMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(ArtifactPouch.SIZE));
    }

    public ArtifactMenu(int id, Inventory inventory, Container pouch) {
        super(ModMenus.ARTIFACTS.get(), id);
        this.pouch = pouch;
        for (int slot = 0; slot < Artifacts.SLOTS; slot++) {
            this.addSlot(new ArtifactSlot(inventory.player, slot, WORN_X + slot * WORN_DISTANCE, WORN_Y));
        }
        for (int slot = 0; slot < ArtifactPouch.STORAGE; slot++) {
            this.addSlot(new ArtifactSlot(inventory.player, Artifacts.SLOTS + slot,
                POUCH_X + slot % POUCH_COLUMNS * 18, POUCH_Y + slot / POUCH_COLUMNS * 18));
        }
        this.addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
    }

    private final class ArtifactSlot extends Slot {
        private final Player player;

        private ArtifactSlot(Player player, int index, int x, int y) {
            super(ArtifactMenu.this.pouch, index, x, y);
            this.player = player;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (ArtifactMenu.this.pouch instanceof ArtifactPouch real) {
                return real.accepts(this.getContainerSlot(), stack);
            }
            if (!(stack.getItem() instanceof ArtifactItem) || this.getContainerSlot() >= Artifacts.SLOTS) {
                return stack.getItem() instanceof ArtifactItem;
            }
            for (int other = 0; other < Artifacts.SLOTS; other++) {
                if (other != this.getContainerSlot() && this.container.getItem(other).is(stack.getItem())) {
                    return false;
                }
            }
            return Artifacts.isSlotOpen(this.player, this.getContainerSlot());
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !(player instanceof ServerPlayer serverPlayer) || this.pouch == ArtifactPouch.of(serverPlayer);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index < ArtifactPouch.SIZE
            ? this.moveItemStackTo(stack, ArtifactPouch.SIZE, this.slots.size(), true)
            : stack.getItem() instanceof ArtifactItem && this.moveItemStackTo(stack, 0, ArtifactPouch.SIZE, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }
}
