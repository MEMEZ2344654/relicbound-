package com.relicbound.client.armor;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;

/** A 3D armor model showing one slot. It copies its pose from the model it replaces, so every wearer animates correctly. */
final class ArmorModel extends HumanoidModel<HumanoidRenderState> {
    private final HumanoidModel<HumanoidRenderState> original;

    @SuppressWarnings("unchecked")
    ArmorModel(ModelPart root, EquipmentSlot slot, HumanoidModel<?> original) {
        super(root);
        // The original always belongs to the renderer that supplies the state, so the types match.
        this.original = (HumanoidModel<HumanoidRenderState>) original;
        this.head.visible = slot == EquipmentSlot.HEAD;
        this.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
        this.rightArm.visible = slot == EquipmentSlot.CHEST;
        this.leftArm.visible = slot == EquipmentSlot.CHEST;
        this.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
        this.leftLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        this.original.setupAnim(state);
        copyPose(this.original.head, this.head);
        copyPose(this.original.body, this.body);
        copyPose(this.original.rightArm, this.rightArm);
        copyPose(this.original.leftArm, this.leftArm);
        copyPose(this.original.rightLeg, this.rightLeg);
        copyPose(this.original.leftLeg, this.leftLeg);
    }

    private static void copyPose(ModelPart from, ModelPart to) {
        to.loadPose(from.storePose());
    }
}
