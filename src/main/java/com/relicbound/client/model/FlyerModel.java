package com.relicbound.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Map;

/** Moves things with wings but without legs. A jaw is optional. */
public final class FlyerModel extends EntityModel<DungeonMobRenderState> {
    private static final float DEGREE = (float) Math.PI / 180.0F;

    private final ModelPart body;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightTip;
    private final ModelPart leftTip;
    private final ModelPart tail;
    private final ModelPart jaw;

    public FlyerModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightTip = this.rightWing.getChild("right_tip");
        this.leftTip = this.leftWing.getChild("left_tip");
        this.tail = this.body.getChild("tail");
        this.jaw = this.body.hasChild("jaw") ? this.body.getChild("jaw") : new ModelPart(List.of(), Map.of());
    }

    @Override
    public void setupAnim(DungeonMobRenderState state) {
        super.setupAnim(state);
        this.body.xRot = state.xRot * DEGREE;
        this.body.y += Mth.sin(state.ageInTicks * 0.1F) * 0.8F;
        float beat = Mth.sin(state.ageInTicks * 0.25F);
        float tip = Mth.sin(state.ageInTicks * 0.25F - 0.9F);
        this.rightWing.zRot = beat * 0.4F;
        this.leftWing.zRot = -beat * 0.4F;
        this.rightTip.zRot = tip * 0.45F;
        this.leftTip.zRot = -tip * 0.45F;
        this.tail.yRot = Mth.sin(state.ageInTicks * 0.13F) * 0.2F;
        this.tail.xRot = Mth.sin(state.ageInTicks * 0.1F) * 0.12F;
        this.jaw.xRot = 0.35F + Mth.sin(state.ageInTicks * 0.16F) * 0.12F + Mth.sin(state.attackTime * (float) Math.PI) * 0.7F;
    }
}
