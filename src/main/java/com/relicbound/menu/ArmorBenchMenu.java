package com.relicbound.menu;

import com.relicbound.armor.ArmorDesign;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorSet;
import com.relicbound.armor.ArmorSets;
import com.relicbound.armor.ArmorUnlocks;
import com.relicbound.armor.ArmorUpgrades;
import com.relicbound.armor.MaterialCost;
import com.relicbound.block.ModBlocks;
import com.relicbound.item.ArmorBoxItem;
import com.relicbound.item.ModItems;
import com.relicbound.loot.GearRoller;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The armor bench. With an empty work slot it crafts whole sets. With a box or a single piece in the slot it upgrades and
 * customizes that instead. The client only sends what it wants to do; every check and every change happens here.
 */
public final class ArmorBenchMenu extends AbstractContainerMenu {
    public static final int WORK_SLOT = 0;
    public static final int WORK_SLOT_X = 9;
    public static final int WORK_SLOT_Y = 123;
    public static final int INVENTORY_X = 48;
    public static final int INVENTORY_Y = 154;
    private static final int INVENTORY_START = 1;
    private static final int HOTBAR_START = 28;
    private static final int INVENTORY_END = 37;

    private final Player player;
    private final ContainerLevelAccess access;
    private final DataSlot unlockedSets = DataSlot.standalone();
    private final Container workContainer = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            ArmorBenchMenu.this.slotsChanged(this);
        }
    };

    /** Client side. */
    public ArmorBenchMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public ArmorBenchMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.ARMOR_BENCH.get(), id);
        this.player = inventory.player;
        this.access = access;
        this.addSlot(new Slot(this.workContainer, 0, WORK_SLOT_X, WORK_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isWorkable(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
        this.addDataSlot(this.unlockedSets);
        this.updateUnlockedSets();
    }

    private static boolean isWorkable(ItemStack stack) {
        return stack.getItem() instanceof ArmorPieceItem || !relicPieces(stack).isEmpty();
    }

    /** The mod's armor pieces in a stack: the piece itself, or the contents of a box. */
    public static List<ItemStack> relicPieces(ItemStack stack) {
        if (stack.getItem() instanceof ArmorPieceItem) {
            return List.of(stack);
        }
        if (stack.is(ModItems.ARMOR_BOX.get())) {
            return ArmorBoxItem.pieces(stack).stream().filter(piece -> piece.getItem() instanceof ArmorPieceItem).toList();
        }
        return List.of();
    }

    public ItemStack workItem() {
        return this.workContainer.getItem(0);
    }

    public boolean isUnlocked(int setIndex) {
        return (this.unlockedSets.get() >>> setIndex & 1) != 0;
    }

    /** Pieces the next upgrade raises. A box can hold pieces of several sets, so only one set is upgraded at a time. */
    public List<ItemStack> piecesToUpgrade(List<ItemStack> pieces) {
        List<ItemStack> lowest = ArmorUpgrades.piecesToUpgrade(pieces);
        if (lowest.isEmpty()) {
            return lowest;
        }
        ArmorSet set = ((ArmorPieceItem) lowest.getFirst().getItem()).set();
        return lowest.stream().filter(piece -> ((ArmorPieceItem) piece.getItem()).set() == set).toList();
    }

    public void craft(int setIndex, int mainColor, ArmorDesign design) {
        if (!(this.player instanceof ServerPlayer serverPlayer) || setIndex < 0 || setIndex >= ArmorSets.ALL.size() || !this.workItem().isEmpty()) {
            return;
        }
        ArmorSet set = ArmorSets.ALL.get(setIndex);
        if (ArmorUnlocks.isUnlocked(serverPlayer, set) && MaterialCost.pay(serverPlayer, set.cost())) {
            ItemStack box = ArmorBoxItem.packNewSet(set, mainColor, design);
            List<ItemStack> pieces = ArmorBoxItem.pieces(box);
            for (ItemStack piece : pieces) {
                GearRoller.roll(piece, GearRoller.Source.CRAFTED, GearRoller.luck(serverPlayer), 0, serverPlayer.getRandom());
            }
            ArmorBoxItem.setPieces(box, pieces);
            box.onCraftedBy(serverPlayer, 1);
            this.workContainer.setItem(0, box);
            this.celebrate(ModSounds.ARMOR_BENCH_FORGE.get());
        }
    }

    public void upgrade() {
        ItemStack work = this.workItem().copy();
        List<ItemStack> all = this.editablePieces(work);
        List<ItemStack> pieces = this.piecesToUpgrade(all.stream().filter(piece -> piece.getItem() instanceof ArmorPieceItem).toList());
        if (!pieces.isEmpty() && MaterialCost.pay(this.player, ArmorUpgrades.cost(pieces))) {
            pieces.forEach(ArmorUpgrades::levelUp);
            this.finishWork(work, all);
            this.celebrate(ModSounds.ARMOR_BENCH_UPGRADE.get());
        }
    }

    public void customize(int mainColor, ArmorDesign design) {
        ItemStack work = this.workItem().copy();
        List<ItemStack> all = this.editablePieces(work);
        boolean changed = false;
        for (ItemStack piece : all) {
            if (piece.getItem() instanceof ArmorPieceItem) {
                ArmorBoxItem.applyDesign(piece, mainColor, design);
                changed = true;
            }
        }
        if (changed) {
            this.finishWork(work, all);
        }
    }

    /** Stacks that may be changed and then handed to {@link #finishWork}. */
    private List<ItemStack> editablePieces(ItemStack work) {
        return work.is(ModItems.ARMOR_BOX.get()) ? ArmorBoxItem.pieces(work) : List.of(work);
    }

    private void finishWork(ItemStack work, List<ItemStack> pieces) {
        if (work.is(ModItems.ARMOR_BOX.get())) {
            ArmorBoxItem.setPieces(work, pieces);
        }
        this.workContainer.setItem(0, work);
    }

    private void celebrate(SoundEvent sound) {
        this.access.execute((level, pos) -> {
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
                Vec3 top = Vec3.atBottomCenterOf(pos).add(0.0, 1.1, 0.0);
                serverLevel.sendParticles(ParticleTypes.ENCHANT, top.x, top.y + 0.6, top.z, 30, 0.3, 0.3, 0.3, 0.5);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, top.x, top.y, top.z, 12, 0.3, 0.1, 0.3, 0.2);
            }
        });
    }

    private void updateUnlockedSets() {
        if (this.player instanceof ServerPlayer serverPlayer) {
            this.unlockedSets.set(ArmorUnlocks.unlockedMask(serverPlayer));
        }
    }

    @Override
    public void broadcastChanges() {
        this.updateUnlockedSets();
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.ARMOR_BENCH.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index == WORK_SLOT) {
            moved = this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true);
        } else {
            moved = isWorkable(stack) && this.moveItemStackTo(stack, WORK_SLOT, WORK_SLOT + 1, false)
                || (index < HOTBAR_START
                    ? this.moveItemStackTo(stack, HOTBAR_START, INVENTORY_END, false)
                    : this.moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false));
        }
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

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.workContainer));
    }
}
