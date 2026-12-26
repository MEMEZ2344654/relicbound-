package com.relicbound.client.model;

import com.relicbound.boss.BossAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Moves everything with a head and two arms, from skeletons to bosses. Legs, robes and floating shards are optional. */
public final class HumanoidMobModel extends EntityModel<DungeonMobRenderState> {
    private static final float DEGREE = (float) Math.PI / 180.0F;

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart orbit;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart trail;
    /** Long legs swing less far. */
    private final float stride;

    public HumanoidMobModel(ModelPart root, Function<Identifier, RenderType> renderType, float stride) {
        super(root, renderType);
        this.stride = stride;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        ModelPart nothing = new ModelPart(List.of(), Map.of());
        this.orbit = root.hasChild("orbit") ? root.getChild("orbit") : nothing;
        this.rightWing = this.body.hasChild("right_wing") ? this.body.getChild("right_wing") : nothing;
        this.leftWing = this.body.hasChild("left_wing") ? this.body.getChild("left_wing") : nothing;
        this.rightLeg = root.hasChild("right_leg") ? root.getChild("right_leg") : nothing;
        this.leftLeg = root.hasChild("left_leg") ? root.getChild("left_leg") : nothing;
        this.trail = this.body.hasChild("tail") ? this.body.getChild("tail") : this.body.hasChild("skirt") ? this.body.getChild("skirt")
            : this.body.hasChild("cape") ? this.body.getChild("cape") : nothing;
    }

    @Override
    public void setupAnim(DungeonMobRenderState state) {
        super.setupAnim(state);
        this.head.xRot = state.xRot * DEGREE;
        this.head.yRot = state.yRot * DEGREE;
        float swing = Mth.cos(state.walkAnimationPos * 0.6662F * this.stride) * Math.min(state.walkAnimationSpeed, 1.0F) * this.stride;
        this.rightLeg.xRot = swing * 1.2F;
        this.leftLeg.xRot = -swing * 1.2F;
        this.rightArm.xRot = -swing * 0.8F;
        this.leftArm.xRot = swing * 0.8F;
        float breath = Mth.sin(state.ageInTicks * 0.08F) * 0.05F;
        this.rightArm.zRot = 0.08F + breath;
        this.leftArm.zRot = -0.08F - breath;
        this.trail.xRot += Math.min(state.walkAnimationSpeed, 1.0F) * 0.35F + Mth.sin(state.ageInTicks * 0.1F) * 0.06F;
        float beat = Mth.sin(state.ageInTicks * 0.22F) * 0.35F;
        this.rightWing.yRot += beat;
        this.leftWing.yRot -= beat;
        this.orbit.yRot = state.ageInTicks * 0.06F;
        this.orbit.y += Mth.sin(state.ageInTicks * 0.09F) * 1.5F;

        if (state.attackTime > 0.0F) {
            this.raiseArms(-Mth.sin(state.attackTime * (float) Math.PI) * 1.9F - 0.3F, -0.6F);
        }
        if (state.casting) {
            float shake = Mth.sin(state.ageInTicks * 0.9F) * 0.06F;
            this.raiseArms(-1.9F + shake, -1.9F - shake);
        }
        if (state.animation != BossAnimation.NONE) {
            this.play(state.animation, state.animationTime);
        }
    }

    private void raiseArms(float right, float left) {
        this.rightArm.xRot = right;
        this.leftArm.xRot = left;
    }

    /** From 0 before {@code start} to 1 after {@code end}, slow at both ends. */
    private static float ease(float time, float start, float end) {
        float share = Mth.clamp((time - start) / (end - start), 0.0F, 1.0F);
        return share * share * (3.0F - 2.0F * share);
    }

    private void play(BossAnimation animation, float time) {
        switch (animation) {
            case CLEAVE -> {
                float up = ease(time, 0.0F, 11.0F);
                float down = ease(time, 14.0F, 17.0F);
                float back = ease(time, 22.0F, 32.0F);
                float twist = (0.7F * up - 1.5F * down) * (1.0F - back);
                this.body.yRot = twist;
                this.head.yRot += twist * 0.4F;
                this.rightArm.xRot = (-2.7F * up + 2.0F * down) * (1.0F - back);
                this.rightArm.yRot = twist;
                this.rightArm.zRot = 0.5F * up * (1.0F - down);
                this.leftArm.xRot = 0.5F * up * (1.0F - back);
            }
            case CLAWS -> {
                float swing = time % 12.0F;
                float share = ease(swing, 0.0F, 8.0F) - 1.8F * ease(swing, 9.0F, 12.0F);
                boolean right = (int) (time / 12.0F) % 2 == 0;
                float active = 1.0F - ease(time, 38.0F, 46.0F);
                ModelPart arm = right ? this.rightArm : this.leftArm;
                arm.xRot = -2.2F * share * active - 0.3F;
                this.body.yRot = (right ? 0.5F : -0.5F) * share * active;
                this.lean(0.2F * active);
            }
            case SLAM -> {
                float up = ease(time, 0.0F, 11.0F);
                float down = ease(time, 12.0F, 15.0F);
                float back = ease(time, 22.0F, 32.0F);
                float arms = (-2.9F * up + 2.3F * down) * (1.0F - back);
                this.raiseArms(arms, arms);
                this.lean(0.35F * down * (1.0F - back) - 0.12F * up * (1.0F - down));
            }
            case CAST -> {
                float up = ease(time, 0.0F, 9.0F);
                this.raiseArms(-1.6F * up + Mth.sin(time * 0.7F) * 0.1F, -1.6F * up - Mth.sin(time * 0.7F) * 0.1F);
            }
            case INVOKE -> {
                float up = ease(time, 0.0F, 10.0F);
                this.raiseArms(-2.8F * up, -2.8F * up);
                this.rightArm.zRot = -0.45F * up + Mth.sin(time * 0.6F) * 0.08F;
                this.leftArm.zRot = 0.45F * up - Mth.sin(time * 0.6F) * 0.08F;
                this.head.xRot -= 0.4F * up;
            }
            case CHARGE -> {
                float low = ease(time, 0.0F, 14.0F);
                this.lean(0.45F * low);
                this.raiseArms(0.8F * low, 0.8F * low);
                if (time > 20.0F) {
                    this.rightLeg.xRot = Mth.cos(time * 0.9F) * 0.7F;
                    this.leftLeg.xRot = -Mth.cos(time * 0.9F) * 0.7F;
                }
            }
            case BREATH -> {
                float back = ease(time, 0.0F, 13.0F);
                float out = ease(time, 15.0F, 19.0F);
                this.lean(-0.25F * back + 0.45F * out);
                this.raiseArms(0.5F * back, 0.5F * back);
                this.head.xRot += Mth.sin(time * 1.4F) * 0.05F * out;
            }
            case STUNNED -> {
                this.lean(0.3F + Mth.sin(time * 0.15F) * 0.05F);
                this.head.xRot = 0.5F;
                this.head.yRot = Mth.sin(time * 0.15F) * 0.4F;
                this.raiseArms(0.15F, 0.15F);
            }
            case ROAR -> {
                float up = ease(time, 0.0F, 10.0F);
                this.head.xRot = -0.6F * up + Mth.sin(time * 1.8F) * 0.05F;
                this.lean(-0.2F * up);
                this.raiseArms(-0.4F * up, -0.4F * up);
                this.rightArm.zRot = 1.1F * up;
                this.leftArm.zRot = -1.1F * up;
            }
            case NONE -> {
            }
        }
    }

    /** Bends the body at the hip, and moves head and arms along with it. */
    private void lean(float angle) {
        ModelPart hip = this.rightLeg;
        float height = Math.max(8.0F, (hip.y == 0.0F ? 12.0F : hip.y) - this.body.y);
        this.body.xRot = angle;
        float forward = Mth.sin(angle) * height;
        float down = (1.0F - Mth.cos(angle)) * height;
        for (ModelPart part : List.of(this.body, this.head, this.rightArm, this.leftArm)) {
            part.z -= forward;
            part.y += down;
        }
    }
}
