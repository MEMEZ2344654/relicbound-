package com.relicbound.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.relicbound.Relicbound;
import com.relicbound.item.ModItems;
import com.relicbound.soul.PlayerSoul;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** A crystal in a broken ring of runes that turns slowly and floats up and down. */
public final class PlayerSoulRenderer extends EntityRenderer<PlayerSoul, ThrownItemRenderState> {
    private static final Identifier MODEL = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "player_soul");
    private static final float SCALE = 1.7F;
    private static final int LIGHT = 12;

    private final ItemModelResolver items;
    private final ItemStack look;

    public PlayerSoulRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemModelResolver();
        this.look = new ItemStack(ModItems.SOUL_FRAGMENT.get());
        this.look.set(DataComponents.ITEM_MODEL, MODEL);
    }

    @Override
    protected int getBlockLightLevel(PlayerSoul soul, BlockPos pos) {
        return Math.max(LIGHT, super.getBlockLightLevel(soul, pos));
    }

    @Override
    public ThrownItemRenderState createRenderState() {
        return new ThrownItemRenderState();
    }

    @Override
    public void extractRenderState(PlayerSoul soul, ThrownItemRenderState state, float partialTick) {
        super.extractRenderState(soul, state, partialTick);
        this.items.updateForNonLiving(state.item, this.look, ItemDisplayContext.GROUND, soul);
    }

    @Override
    public void submit(ThrownItemRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0F, 0.06F + 0.05F * Mth.sin(state.ageInTicks * 0.07F), 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * 1.6F));
        pose.scale(SCALE, SCALE, SCALE);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
