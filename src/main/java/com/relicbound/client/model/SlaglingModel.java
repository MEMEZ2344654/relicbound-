package com.relicbound.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.List;

/** A lump on four short legs that bobs while it runs. */
public final class SlaglingModel extends EntityModel<DungeonMobRenderState> {
    private final ModelPart body;
    private final List<ModelPart> legs;

    public SlaglingModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.legs = List.of(root.getChild("leg_a"), root.getChild("leg_b"), root.getChild("leg_d"), root.getChild("leg_c"));
    }

    @Override
    public void setupAnim(DungeonMobRenderState state) {
        super.setupAnim(state);
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);
        for (int leg = 0; leg < this.legs.size(); leg++) {
            this.legs.get(leg).xRot = Mth.cos(state.walkAnimationPos * 1.4F + leg * (float) Math.PI) * speed;
        }
        this.body.y += Mth.sin(state.ageInTicks * 0.15F) * 0.4F - Math.abs(Mth.sin(state.walkAnimationPos * 1.4F)) * speed * 1.5F;
        this.body.zRot = Mth.cos(state.walkAnimationPos * 0.7F) * speed * 0.12F;
        this.body.xRot = -Mth.sin(state.attackTime * (float) Math.PI) * 0.6F;
    }
}
