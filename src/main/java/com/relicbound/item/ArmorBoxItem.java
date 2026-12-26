package com.relicbound.item;

import com.relicbound.armor.ArmorDesign;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorSet;
import com.relicbound.armor.ModDataComponents;
import com.relicbound.entity.ArmorDisplay;
import com.relicbound.entity.ModEntities;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** A box holding up to four armor pieces. Using it on a block sets up an {@link ArmorDisplay} wearing them. */
public final class ArmorBoxItem extends Item {
    public ArmorBoxItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Packs pieces, ordered from head to feet, into a new box. Missing pieces are empty stacks. */
    public static ItemStack pack(List<ItemStack> pieces) {
        ItemStack box = new ItemStack(ModItems.ARMOR_BOX.get());
        setPieces(box, pieces);
        return box;
    }

    /** Creates a whole set with the given look, already boxed. */
    public static ItemStack packNewSet(ArmorSet set, int mainColor, ArmorDesign design) {
        return pack(ArmorSet.PIECES.stream().map(type -> {
            ItemStack piece = new ItemStack(ModItems.armorPiece(set, type));
            applyDesign(piece, mainColor, design);
            return piece;
        }).toList());
    }

    public static void applyDesign(ItemStack piece, int mainColor, ArmorDesign design) {
        piece.set(DataComponents.DYED_COLOR, new DyedItemColor(mainColor));
        piece.set(ModDataComponents.ARMOR_DESIGN.get(), design);
    }

    /** Copies of the pieces, always four entries from head to feet. */
    public static NonNullList<ItemStack> pieces(ItemStack box) {
        NonNullList<ItemStack> pieces = NonNullList.withSize(ArmorSet.PIECES.size(), ItemStack.EMPTY);
        box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(pieces);
        return pieces;
    }

    public static void setPieces(ItemStack box, List<ItemStack> pieces) {
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(pieces));
        box.remove(DataComponents.DYED_COLOR);
        for (ItemStack piece : pieces) {
            DyedItemColor color = piece.get(DataComponents.DYED_COLOR);
            if (color != null) {
                box.set(DataComponents.DYED_COLOR, color);
                break;
            }
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        for (ItemStack piece : pieces(stack)) {
            if (piece.getItem() instanceof ArmorPieceItem armor) {
                return Component.translatable("item.relicbound.armor_box.named", armor.set().displayName());
            }
        }
        return super.getName(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() == Direction.DOWN) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = new BlockPlaceContext(context).getClickedPos();
        ItemStack box = context.getItemInHand();
        if (context.getPlayer() != null && !context.getPlayer().mayUseItemAt(pos, context.getClickedFace(), box)) {
            return InteractionResult.FAIL;
        }
        Vec3 floor = Vec3.atBottomCenterOf(pos);
        AABB space = ModEntities.ARMOR_DISPLAY.get().getDimensions().makeBoundingBox(floor);
        if (!context.getLevel().noCollision(null, space) || !context.getLevel().getEntities(null, space).isEmpty()) {
            return InteractionResult.FAIL;
        }

        if (context.getLevel() instanceof ServerLevel level) {
            ArmorDisplay display = ModEntities.ARMOR_DISPLAY.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            if (display == null) {
                return InteractionResult.FAIL;
            }
            float facing = Mth.floor((Mth.wrapDegrees(context.getRotation() - 180.0F) + 22.5F) / 45.0F) * 45.0F;
            display.snapTo(floor, facing, 0.0F);
            display.setYBodyRot(facing);
            display.wear(pieces(box));
            display.setCustomName(box.get(DataComponents.CUSTOM_NAME));
            level.addFreshEntity(display);
            level.playSound(null, pos, ModSounds.ARMOR_BOX_OPEN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.ENCHANT, floor.x, floor.y + 1.2, floor.z, 40, 0.4, 0.7, 0.4, 0.4);
            display.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
        }
        box.consume(1, context.getPlayer());
        return InteractionResult.SUCCESS;
    }
}
