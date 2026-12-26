package com.relicbound.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Moves anything on four legs. */
public final class BeastModel extends EntityModel<DungeonMobRenderState> {
    private static final float DEGREE = (float) Math.PI / 180.0F;

    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    /** Long legs swing less far. */
    private final float stride;

    public BeastModel(ModelPart root, float stride) {
        super(root);
        this.stride = stride;
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
    }

    @Override
    public void setupAnim(DungeonMobRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * DEGREE;
        this.head.yRot += state.yRot * DEGREE;
        // The head snaps forward when it bites or butts.
        this.head.xRot += Mth.sin(state.attackTime * (float) Math.PI) * 0.7F;
        this.head.y += Mth.sin(state.ageInTicks * 0.06F) * 0.3F;
        float swing = Mth.cos(state.walkAnimationPos * 0.6662F * this.stride) * Math.min(state.walkAnimationSpeed, 1.0F) * this.stride * 1.1F;
        this.rightFrontLeg.xRot = swing;
        this.leftHindLeg.xRot = swing;
        this.leftFrontLeg.xRot = -swing;
        this.rightHindLeg.xRot = -swing;
        this.tail.yRot = Mth.sin(state.ageInTicks * 0.12F) * 0.3F;
        this.tail.xRot += Math.min(state.walkAnimationSpeed, 1.0F) * 0.3F;
    }
}
