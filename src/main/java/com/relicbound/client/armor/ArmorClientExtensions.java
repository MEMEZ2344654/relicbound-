package com.relicbound.client.armor;

import com.relicbound.armor.ArmorPieceItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * Swaps Minecraft's flat armor shape for the set's 3D model, on players, armor stands and mobs alike.
 *
 * <p>Forge asks for this while the item is still being constructed, so the set is only looked up when drawing.
 */
public final class ArmorClientExtensions {
    private ArmorClientExtensions() {
    }

    public static IClientItemExtensions create() {
        return new IClientItemExtensions() {
            @Override
            public Model getGenericArmorModel(HumanoidRenderState state, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                return stack.getItem() instanceof ArmorPieceItem piece ? ArmorModels.get(piece.set(), slot, original) : original;
            }
        };
    }
}
