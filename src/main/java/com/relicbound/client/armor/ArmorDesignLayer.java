package com.relicbound.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorDesign;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorSet;
import com.relicbound.armor.Emblem;
import com.relicbound.entity.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Draws the accent color and the emblem over the armor that Minecraft has already drawn. Minecraft itself can tint armor
 * with only one color. Wearers without this layer, such as zombies, show the set's normal accent color instead.
 */
public final class ArmorDesignLayer<S extends HumanoidRenderState, M extends HumanoidModel<? super S>> extends RenderLayer<S, M> {
    /** Above the passes Minecraft uses for armor and its enchantment glint. */
    private static final int ACCENT_ORDER = 6;
    private static final int EMBLEM_ORDER = 7;

    private final ArmorModelSet<? extends HumanoidModel<?>> models;
    private final ArmorModelSet<? extends HumanoidModel<?>> smallModels;

    private ArmorDesignLayer(
        RenderLayerParent<S, M> parent, ArmorModelSet<? extends HumanoidModel<?>> models, ArmorModelSet<? extends HumanoidModel<?>> smallModels
    ) {
        super(parent);
        this.models = models;
        this.smallModels = smallModels;
    }

    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        ArmorModels.clear();
        EntityModelSet modelSet = event.getEntityModels();
        for (PlayerModelType type : event.getModelTypes()) {
            boolean slim = type == PlayerModelType.SLIM;
            var models = ArmorModelSet.bake(
                slim ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR, modelSet, part -> new PlayerModel(part, slim));
            addTo(event.getPlayerRenderer(type), models, models);
            addTo(event.getMannequinRenderer(type), models, models);
        }
        var standModels = ArmorModelSet.bake(ModelLayers.ARMOR_STAND_ARMOR, modelSet, ArmorStandArmorModel::new);
        var smallStandModels = ArmorModelSet.bake(ModelLayers.ARMOR_STAND_SMALL_ARMOR, modelSet, ArmorStandArmorModel::new);
        addTo(event.getEntityRenderer(EntityType.ARMOR_STAND), standModels, smallStandModels);
        addTo(event.getEntityRenderer(ModEntities.ARMOR_DISPLAY.get()), standModels, smallStandModels);
    }

    /** Another mod may have replaced a renderer with something that cannot take layers, so this checks first. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addTo(
        EntityRenderer<?, ?> renderer, ArmorModelSet<? extends HumanoidModel<?>> models, ArmorModelSet<? extends HumanoidModel<?>> smallModels
    ) {
        if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HumanoidModel) {
            living.addLayer(new ArmorDesignLayer(living, models, smallModels));
        }
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        this.submitPiece(poseStack, collector, light, state, state.chestEquipment, EquipmentSlot.CHEST);
        this.submitPiece(poseStack, collector, light, state, state.legsEquipment, EquipmentSlot.LEGS);
        this.submitPiece(poseStack, collector, light, state, state.feetEquipment, EquipmentSlot.FEET);
        this.submitPiece(poseStack, collector, light, state, state.headEquipment, EquipmentSlot.HEAD);
    }

    private void submitPiece(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, ItemStack stack, EquipmentSlot slot) {
        if (!(stack.getItem() instanceof ArmorPieceItem piece) || piece.type().getSlot() != slot) {
            return;
        }
        ArmorSet set = piece.set();
        ArmorDesign design = ArmorPieceItem.design(stack);
        ArmorModel model = ArmorModels.get(set, slot, (state.isBaby ? this.smallModels : this.models).get(slot));
        int color = ARGB.opaque(design.accentColor());
        int accentLight = set.glowing() ? LightTexture.FULL_BRIGHT : light;

        collector.order(ACCENT_ORDER).submitModel(model, state, poseStack, RenderTypes.armorCutoutNoCull(accentTexture(set, slot)),
            accentLight, OverlayTexture.NO_OVERLAY, color, null, 0, null);
        if (slot == EquipmentSlot.CHEST && design.emblem() != Emblem.EMPTY) {
            collector.order(EMBLEM_ORDER).submitModel(model, state, poseStack, RenderTypes.armorCutoutNoCull(EmblemTextures.get(design.emblem())),
                accentLight, OverlayTexture.NO_OVERLAY, color, null, 0, null);
        }
    }

    private static Identifier accentTexture(ArmorSet set, EquipmentSlot slot) {
        String folder = slot == EquipmentSlot.LEGS ? "humanoid_leggings" : "humanoid";
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/entity/equipment/" + folder + "/" + set.name() + "_accent.png");
    }
}
