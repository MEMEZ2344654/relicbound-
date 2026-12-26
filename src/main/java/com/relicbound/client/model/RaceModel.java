package com.relicbound.client.model;

import com.relicbound.client.render.RaceLayer;
import com.relicbound.race.ActiveRace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        TINTED
    }

    private final Map<String, ModelPart> looks = new HashMap<>();

    public RaceModel(ModelPart root, Pass pass) {
        super(root);
        for (String name : RaceMeshes.names(pass)) {
            this.looks.put(name, this.head.hasChild(name) ? this.head.getChild(name) : this.body.getChild(name));
        }
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        ActiveRace race = RaceLayer.raceOf(state);
        List<String> shown = race == null ? List.of() : race.form().looks();
        this.looks.forEach((name, part) -> {
            part.visible = shown.contains(name);
            if (part.visible) {
                animate(name, part, state);
            }
        });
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
