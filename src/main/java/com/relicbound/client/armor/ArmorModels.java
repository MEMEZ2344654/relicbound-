package com.relicbound.client.armor;

import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.client.event.EntityRenderersEvent;

import java.util.HashMap;
import java.util.Map;

/** Creates and remembers the 3D armor models. */
public final class ArmorModels {
    private record Key(ArmorSet set, EquipmentSlot slot, HumanoidModel<?> original) {
    }

    private static final Map<Key, ArmorModel> MODELS = new HashMap<>();

    private ArmorModels() {
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ArmorMeshes.OUTER_LAYERS.forEach((name, layer) -> event.registerLayerDefinition(location(name, false), layer));
        ArmorMeshes.INNER_LAYERS.forEach((name, layer) -> event.registerLayerDefinition(location(name, true), layer));
    }

    /** Resource reloads replace the models of every entity, so ours must be rebuilt too. */
    static void clear() {
        MODELS.clear();
    }

    /** Returns the set's model for one slot, animated in step with the armor model it replaces. */
    static ArmorModel get(ArmorSet set, EquipmentSlot slot, HumanoidModel<?> original) {
        return MODELS.computeIfAbsent(new Key(set, slot, original), key -> {
            ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(location(set.name(), slot == EquipmentSlot.LEGS));
            return new ArmorModel(root, slot, original);
        });
    }

    private static ModelLayerLocation location(String set, boolean inner) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "armor/" + set), inner ? "inner" : "outer");
    }
}
