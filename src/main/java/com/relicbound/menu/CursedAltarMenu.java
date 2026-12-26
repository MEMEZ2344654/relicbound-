package com.relicbound.menu;

import com.relicbound.armor.MaterialCost;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.ArtifactState;
import com.relicbound.block.ModBlocks;
import com.relicbound.item.ModItems;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The cursed altar. Each of an artifact's three upgrades is a choice: more power, or a weaker curse. Artifacts nobody wants
 * can be broken down into shards. The client only says which button was pressed.
 */
public final class CursedAltarMenu extends AbstractContainerMenu {
    public static final int EMPOWER = 0;
    public static final int TEMPER = 1;
    public static final int BREAK_DOWN = 2;

    public static final int ARTIFACT_X = 20;
    public static final int ARTIFACT_Y = 34;
    public static final int INVENTORY_X = 20;
    public static final int INVENTORY_Y = 128;

    private static final int[] SHARDS = {4, 8, 14};
    private static final int[] HEARTS = {0, 1, 2};
    private static final int BASE_SALVAGE = 3;

    private final ContainerLevelAccess access;
    private final Container container = new SimpleContainer(1);

    /** Client side. */
    public CursedAltarMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public CursedAltarMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.CURSED_ALTAR.get(), id);
        this.access = access;
        this.addSlot(new Slot(this.container, 0, ARTIFACT_X, ARTIFACT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof ArtifactItem;
            }
        });
        this.addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
    }

    public ItemStack artifact() {
        return this.container.getItem(0);
    }

    /** What the next upgrade costs. Empty once there are no more. */
    public static List<MaterialCost> cost(ArtifactState state) {
        int next = state.upgrades();
        if (next >= ArtifactState.MAX_UPGRADES) {
            return List.of();
        }
        MaterialCost shards = new MaterialCost(ModItems.CURSED_SHARD, SHARDS[next]);
        return HEARTS[next] == 0 ? List.of(shards) : List.of(shards, new MaterialCost(ModItems.CURSED_HEART, HEARTS[next]));
    }

    public static int salvage(ArtifactState state) {
        return BASE_SALVAGE + state.level();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        ItemStack stack = this.artifact();
        if (!(player instanceof ServerPlayer serverPlayer) || !(stack.getItem() instanceof ArtifactItem)) {
            return false;
        }
        ArtifactState state = ArtifactItem.state(stack);
        if (button == BREAK_DOWN) {
            this.container.setItem(0, ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.CURSED_SHARD.get(), salvage(state)));
            this.celebrate();
            return true;
        }
        if (button != EMPOWER && button != TEMPER || !state.canUpgrade() || !MaterialCost.pay(player, cost(state))) {
            return false;
        }
        ItemStack upgraded = stack.copy();
        ArtifactItem.setState(upgraded, state.withUpgrade(button == EMPOWER));
        this.container.setItem(0, upgraded);
        Progression.award(serverPlayer, "progression/artifact_upgraded");
        this.celebrate();
        return true;
    }

    private void celebrate() {
        this.access.execute((level, pos) -> {
            level.playSound(null, pos, ModSounds.ALTAR_RITUAL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 18, 0.3, 0.2, 0.3, 0.04);
                serverLevel.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.1);
            }
        });
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.CURSED_ALTAR.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index == 0 ? this.moveItemStackTo(stack, 1, this.slots.size(), true)
            : stack.getItem() instanceof ArtifactItem && this.moveItemStackTo(stack, 0, 1, false);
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
        this.access.execute((level, pos) -> this.clearContainer(player, this.container));
    }
}
