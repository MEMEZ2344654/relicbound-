package com.relicbound.client.render;

import com.relicbound.Relicbound;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.resources.Identifier;

/** Draws armor displays like armor stands, made of dark metal instead of wood. */
public final class ArmorDisplayRenderer extends ArmorStandRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/entity/armor_display.png");

    public ArmorDisplayRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(ArmorStandRenderState state) {
        return TEXTURE;
    }
}
