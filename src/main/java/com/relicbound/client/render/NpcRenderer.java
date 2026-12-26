package com.relicbound.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.relicbound.Relicbound;
import com.relicbound.client.model.DungeonMobRenderState;
import com.relicbound.client.model.HumanoidMobModel;
import com.relicbound.client.model.NpcMeshes;
import com.relicbound.client.screen.NpcScreen;
import com.relicbound.npc.NpcProfession;
import com.relicbound.npc.VillageNpc;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.EntityRenderersEvent;

import java.util.EnumMap;
import java.util.Map;

/** Draws people. Each profession has a shape of its own, and several textures. */
public final class NpcRenderer extends MobRenderer<VillageNpc, DungeonMobRenderState, EntityModel<DungeonMobRenderState>> {
    private final Map<NpcProfession, HumanoidMobModel> models = new EnumMap<>(NpcProfession.class);

    public NpcRenderer(EntityRendererProvider.Context context) {
        super(context, model(context, NpcProfession.WANDERER), 0.5F);
        for (NpcProfession profession : NpcProfession.values()) {
            this.models.put(profession, model(context, profession));
        }
    }

    private static HumanoidMobModel model(EntityRendererProvider.Context context, NpcProfession profession) {
        return new HumanoidMobModel(context.bakeLayer(layer(profession)), RenderTypes::entityCutoutNoCull, 1.0F);
    }

    private static ModelLayerLocation layer(NpcProfession profession) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "npc/" + profession.getSerializedName()), "main");
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (NpcProfession profession : NpcProfession.values()) {
            event.registerLayerDefinition(layer(profession), () -> NpcMeshes.of(profession));
        }
    }

    @Override
    public void submit(DungeonMobRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        this.model = this.models.get(state.profession);
        super.submit(state, pose, collector, camera);
    }

    @Override
    public Identifier getTextureLocation(DungeonMobRenderState state) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/entity/npc/" + state.profession.getSerializedName() + "_" + state.look + ".png");
    }

    @Override
    public DungeonMobRenderState createRenderState() {
        return new DungeonMobRenderState();
    }

    @Override
    public void extractRenderState(VillageNpc npc, DungeonMobRenderState state, float partialTick) {
        super.extractRenderState(npc, state, partialTick);
        state.attackTime = npc.getAttackAnim(partialTick);
        state.profession = npc.profession();
        state.look = npc.look();
        if (Minecraft.getInstance().screen instanceof NpcScreen) {
            // The screen shows the name already.
            state.nameTag = null;
        }
    }
}
