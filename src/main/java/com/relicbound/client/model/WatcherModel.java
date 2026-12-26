package com.relicbound.client.model;

import com.relicbound.boss.BossAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/** An eye with lids that open wide before it attacks, and tentacles that trail behind it. */
public final class WatcherModel extends EntityModel<DungeonMobRenderState> {
    private static final int TENTACLES = 6;
    private static final float DEGREE = (float) Math.PI / 180.0F;

    private final ModelPart eye;
    private final ModelPart upperLid;
    private final ModelPart lowerLid;
    private final List<ModelPart> tentacles = new ArrayList<>();
    private final List<ModelPart> tips = new ArrayList<>();

    public WatcherModel(ModelPart root) {
        super(root);
        this.eye = root.getChild("eye");
        this.upperLid = root.getChild("upper_lid");
        this.lowerLid = root.getChild("lower_lid");
        for (int index = 0; index < TENTACLES; index++) {
            ModelPart tentacle = root.getChild("tentacle_" + index);
            this.tentacles.add(tentacle);
            this.tips.add(tentacle.getChild("tip_" + index));
        }
    }

    @Override
    public void setupAnim(DungeonMobRenderState state) {
        super.setupAnim(state);
        float bob = Mth.sin(state.ageInTicks * 0.07F) * 1.5F;
        this.eye.y += bob;
        this.upperLid.y += bob;
        this.lowerLid.y += bob;
        this.eye.xRot = state.xRot * DEGREE * 0.7F;
        this.eye.yRot = state.yRot * DEGREE;

        // Half closed while it waits, wide open while it attacks, nearly shut while it is stunned.
        float open = switch (state.animation) {
            case NONE -> 0.35F + 0.1F * Mth.sin(state.ageInTicks * 0.05F);
            case STUNNED -> 0.0F;
            default -> Math.min(1.0F, 0.35F + state.animationTime * 0.08F);
        };
        // A quick blink now and then.
        if (state.animation == BossAnimation.NONE && state.ageInTicks % 90.0F < 5.0F) {
            open = 0.0F;
        }
        this.upperLid.xRot = -0.55F * open + 0.12F;
        this.lowerLid.xRot = 0.35F * open - 0.05F;

        boolean attacks = state.animation == BossAnimation.INVOKE || state.animation == BossAnimation.ROAR;
        float spread = attacks ? Math.min(1.0F, state.animationTime * 0.1F) : 0.15F;
        for (int index = 0; index < TENTACLES; index++) {
            ModelPart tentacle = this.tentacles.get(index);
            tentacle.y += bob;
            double around = Math.atan2(tentacle.x, tentacle.z);
            float wave = Mth.sin(state.ageInTicks * (attacks ? 0.35F : 0.12F) + index * 1.3F) * 0.18F;
            float bend = spread * 1.1F + wave;
            tentacle.xRot = (float) Math.cos(around) * bend;
            tentacle.zRot = (float) -Math.sin(around) * bend;
            this.tips.get(index).xRot = (float) Math.cos(around) * (bend * 0.8F + wave);
            this.tips.get(index).zRot = (float) -Math.sin(around) * (bend * 0.8F + wave);
        }
    }
}
