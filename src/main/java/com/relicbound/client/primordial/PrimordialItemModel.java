package com.relicbound.client.primordial;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.Relicbound;
import com.relicbound.primordial.PrimordialElement;
import java.util.function.Consumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Draws a primordial item. Its parts really move, everywhere: in the hand, on the ground and in the inventory. */
public final class PrimordialItemModel implements ItemModel, SpecialModelRenderer<ItemDisplayContext> {
    private static final int MILLIS_PER_FRAME = 110;
    /** Long enough for nobody to notice that time starts over. */
    private static final long LOOP_MILLIS = 1_800_000L;
    private static final float HALF_SIZE = 0.8F;

    private final PrimordialElement element;
    private final ModelRenderProperties properties;
    private final Identifier texture;

    private PrimordialItemModel(PrimordialElement element, ModelRenderProperties properties) {
        this.element = element;
        this.properties = properties;
        this.texture = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/entity/primordial/" + element.getSerializedName() + ".png");
    }

    /** Must run before item models are read. Minecraft has no public way to add a kind of item model, and neither has Forge. */
    public static void register() {
        ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends ItemModel.Unbaked>> kinds =
            ObfuscationReflectionHelper.getPrivateValue(ItemModels.class, null, "ID_MAPPER");
        kinds.put(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "primordial"), Unbaked.MAP_CODEC);
    }

    @Override
    public void update(ItemStackRenderState state, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        state.appendModelIdentityElement(this);
        // Otherwise the inventory would draw it only once.
        state.setAnimated();
        ItemStackRenderState.LayerRenderState layer = state.newLayer();
        layer.setExtents(() -> new Vector3fc[] {new Vector3f(0.5F - HALF_SIZE, 0.5F - HALF_SIZE, 0.2F), new Vector3f(0.5F + HALF_SIZE, 0.5F + HALF_SIZE, 0.8F)});
        layer.setupSpecialModel(this, context);
        this.properties.applyToLayer(layer, context);
    }

    @Override
    public void submit(@Nullable ItemDisplayContext argument, ItemDisplayContext context, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        long now = Util.getMillis() % LOOP_MILLIS;
        float time = now / 1000.0F;
        int frame = (int) (now / MILLIS_PER_FRAME) % Brush.FRAMES;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutNoCull(this.texture),
            (pose, buffer) -> PrimordialShapes.draw(this.element, new Brush(pose, buffer, light, overlay, frame), true, time));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(this.texture),
            (pose, buffer) -> PrimordialShapes.draw(this.element, new Brush(pose, buffer, light, overlay, frame), false, time));
        poseStack.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> corners) {
        corners.accept(new Vector3f(0.5F - HALF_SIZE, 0.5F - HALF_SIZE, 0.2F));
        corners.accept(new Vector3f(0.5F + HALF_SIZE, 0.5F + HALF_SIZE, 0.8F));
    }

    @Override
    public ItemDisplayContext extractArgument(ItemStack stack) {
        return ItemDisplayContext.NONE;
    }

    /** What the item's file says. The base model only holds how the item is turned in the hand and elsewhere. */
    public record Unbaked(Identifier base, PrimordialElement element) implements ItemModel.Unbaked {
        static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base),
            PrimordialElement.CODEC.fieldOf("element").forGetter(Unbaked::element)
        ).apply(instance, Unbaked::new));

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            ResolvedModel model = context.blockModelBaker().getModel(this.base);
            return new PrimordialItemModel(this.element, ModelRenderProperties.fromResolvedModel(context.blockModelBaker(), model, model.getTopTextureSlots()));
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(this.base);
        }
    }
}
