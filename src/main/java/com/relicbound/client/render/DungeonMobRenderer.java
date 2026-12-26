package com.relicbound.client.render;

import com.relicbound.Relicbound;
import com.relicbound.boss.BossAnimation;
import com.relicbound.boss.DungeonBoss;
import com.relicbound.client.model.DungeonMobRenderState;
import com.relicbound.entity.GaleSprite;
import com.relicbound.entity.Riftwalker;
import com.relicbound.entity.RuneAcolyte;
import com.relicbound.entity.WailingShade;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** Draws a dungeon mob, with a second texture on top for the parts that glow in the dark. */
public final class DungeonMobRenderer<T extends Mob> extends MobRenderer<T, DungeonMobRenderState, EntityModel<DungeonMobRenderState>> {
    private static final float BABY_SCALE = 0.5F;

    private final Identifier texture;

    public DungeonMobRenderer(EntityRendererProvider.Context context, EntityModel<DungeonMobRenderState> model, float shadow, String name) {
        super(context, model, shadow);
        this.texture = texture(name);
        RenderType glow = RenderTypes.eyes(texture(name + "_glow"));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/entity/mob/" + name + ".png");
    }

    @Override
    public Identifier getTextureLocation(DungeonMobRenderState state) {
        return this.texture;
    }

    @Override
    public DungeonMobRenderState createRenderState() {
        return new DungeonMobRenderState();
    }

    @Override
    public void extractRenderState(T mob, DungeonMobRenderState state, float partialTick) {
        super.extractRenderState(mob, state, partialTick);
        if (state.isBaby) {
            state.scale *= BABY_SCALE;
        }
        state.attackTime = mob.getAttackAnim(partialTick);
        state.casting = mob.isAggressive() && !(mob instanceof DungeonBoss) && isCaster(mob);
        state.animation = mob instanceof DungeonBoss boss ? boss.animation() : BossAnimation.NONE;
        state.animationTime = mob instanceof DungeonBoss boss ? boss.animationTime(partialTick) : 0.0F;
    }

    /** Other mobs are aggressive all the time while they chase someone. */
    private static boolean isCaster(Mob mob) {
        return mob instanceof WailingShade || mob instanceof RuneAcolyte || mob instanceof GaleSprite || mob instanceof Riftwalker;
    }
}
