package com.relicbound.client.model;

import com.relicbound.client.render.RaceLayer;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.BeastForms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Horns, wings, tails and everything else that races add to a player. All of them are always part of the model, and only
 * those that belong to the player's current form are shown.
 */
public final class RaceModel extends HumanoidModel<AvatarRenderState> {
    /** What the parts are colored with. */
    public enum Pass {
        /** The player's own skin. */
        SKIN,
        /** Colors of their own, like horn and gold. */
        NATURAL,
        /** The color of the race. */
        TINTED,
        /** The fur of the animal the player chose. */
        BEAST
    }

    /** A part like the paws belongs to several joints. */
    private final Map<String, List<ModelPart>> looks = new HashMap<>();

    public RaceModel(ModelPart root, Pass pass) {
        super(root);
        for (String name : RaceMeshes.names(pass)) {
            this.looks.put(name, Stream.of(this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)
                .filter(joint -> joint.hasChild(name)).map(joint -> joint.getChild(name)).toList());
        }
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        ActiveRace race = RaceLayer.raceOf(state);
        List<String> shown = race == null ? List.of() : race.form().looks();
        BeastForms.Form form = RaceLayer.beastFormOf(state);
        this.looks.forEach((name, parts) -> {
            boolean visible = shown.contains(name) || isPartOf(name, form);
            for (ModelPart part : parts) {
                part.visible = visible;
                if (visible) {
                    animate(name, part, state);
                }
            }
        });
    }

    private static boolean isPartOf(String name, BeastForms.Form form) {
        return name.startsWith("half_") && form != BeastForms.Form.NONE || name.startsWith("were_") && form == BeastForms.Form.FULL;
    }

    /** One arm with nothing but its paw, for the first person view. */
    public ModelPart paw(HumanoidArm side) {
        ModelPart arm = side == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
        arm.resetPose();
        arm.visible = true;
        arm.zRot = side == HumanoidArm.RIGHT ? 0.1F : -0.1F;
        this.looks.forEach((name, parts) -> parts.forEach(part -> part.visible = isPartOf(name, BeastForms.Form.HALF)));
        return arm;
    }

    private static void animate(String name, ModelPart part, AvatarRenderState state) {
        float walk = Math.min(state.walkAnimationSpeed, 1.0F);
        if (name.contains("wings")) {
            boolean airborne = Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(state.id) instanceof Player player && !player.onGround()
                && !player.isInWater() && !player.isPassenger();
            float beat = airborne ? Mth.sin(state.ageInTicks * 0.45F) * 0.5F + 0.1F
                : Mth.sin(state.ageInTicks * (state.isCrouching ? 0.05F : 0.09F)) * 0.12F + walk * 0.15F;
            part.getChild("right").yRot += beat;
            part.getChild("left").yRot -= beat;
        } else if (name.contains("tail")) {
            part.yRot += Mth.sin(state.ageInTicks * 0.08F) * 0.18F;
            part.xRot += walk * 0.35F;
        } else if (name.contains("halo")) {
            part.y += Mth.sin(state.ageInTicks * 0.07F) * 0.4F;
            part.yRot = state.ageInTicks * 0.02F;
        } else if (name.contains("orbs")) {
            part.yRot = state.ageInTicks * 0.05F;
            part.y += Mth.sin(state.ageInTicks * 0.09F) * 0.8F;
        }
    }
}
