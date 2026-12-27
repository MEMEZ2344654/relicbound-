package com.relicbound.client.primordial;

import com.relicbound.Relicbound;
import com.relicbound.entity.ShadowTwin;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;

/** Draws the shadow of a player: their own skin, almost black, with two eyes in it. */
public final class ShadowTwinRenderer extends HumanoidMobRenderer<ShadowTwin, ShadowTwinRenderer.State, HumanoidModel<ShadowTwinRenderer.State>> {
    private static final int SHADOW = 0xFF2A2036;
    private static final int FADED = 0x552A2036;
    private static final RenderType EYES = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/entity/mob/shadow_twin_eyes.png"));

    static final class State extends HumanoidRenderState {
        private Identifier skin = DefaultPlayerSkin.getDefaultTexture();
        private boolean faded;
    }

    public ShadowTwinRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER), RenderTypes::entityTranslucent), 0.5F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ShadowTwin twin, State state, float partialTick) {
        super.extractRenderState(twin, state, partialTick);
        state.faded = twin.isFaded();
        if (twin.level().getEntity(twin.modelId()) instanceof AbstractClientPlayer player) {
            state.skin = player.getSkin().body().texturePath();
        }
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.skin;
    }

    @Override
    protected int getModelTint(State state) {
        return state.faded ? FADED : SHADOW;
    }
}
