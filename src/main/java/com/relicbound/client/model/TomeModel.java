package com.relicbound.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** A book that flaps its covers and snaps them shut to bite. */
public final class TomeModel extends EntityModel<DungeonMobRenderState> {
    private final ModelPart rightCover;
    private final ModelPart leftCover;
    private final ModelPart teeth;

    public TomeModel(ModelPart root) {
        super(root);
        this.rightCover = root.getChild("right_cover");
        this.leftCover = root.getChild("left_cover");
        this.teeth = root.getChild("teeth");
    }

    @Override
    public void setupAnim(DungeonMobRenderState state) {
        super.setupAnim(state);
        float open = 0.45F + Mth.sin(state.ageInTicks * 0.5F) * 0.25F;
        if (state.attackTime > 0.0F) {
            open = 1.4F - Mth.sin(state.attackTime * (float) Math.PI) * 0.3F;
        }
        this.rightCover.yRot = open;
        this.leftCover.yRot = -open;
        this.root().xRot = state.xRot * (float) Math.PI / 180.0F;
        this.root().y += Mth.sin(state.ageInTicks * 0.12F) * 1.2F;
        this.teeth.visible = state.attackTime > 0.0F;
    }
}
