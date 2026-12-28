package com.relicbound.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.relicbound.Relicbound;
import com.relicbound.client.model.RaceMeshes;
import com.relicbound.client.model.RaceModel;
import com.relicbound.config.ClientConfig;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.BeastForms;
import com.relicbound.race.ClientRaces;
import com.relicbound.race.Races;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderArmEvent;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** Lets everyone see what race a player is. */
public final class RaceLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final int ORDER = 1;
    private static final Identifier NATURAL = texture("natural");
    private static final Identifier TINTED = texture("tinted");

    private static @Nullable RaceModel firstPerson;

    private final Map<RaceModel.Pass, RaceModel> models = new EnumMap<>(RaceModel.Pass.class);

    private RaceLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet modelSet) {
        super(parent);
        for (RaceModel.Pass pass : RaceModel.Pass.values()) {
            this.models.put(pass, new RaceModel(modelSet.bakeLayer(location(pass)), pass));
        }
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/entity/race/" + name + ".png");
    }

    private static ModelLayerLocation location(RaceModel.Pass pass) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "race"), pass.name().toLowerCase(Locale.ROOT));
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(location(RaceModel.Pass.SKIN), RaceMeshes::skin);
        event.registerLayerDefinition(location(RaceModel.Pass.NATURAL), RaceMeshes::natural);
        event.registerLayerDefinition(location(RaceModel.Pass.TINTED), RaceMeshes::tinted);
        event.registerLayerDefinition(location(RaceModel.Pass.BEAST), RaceMeshes::beast);
    }

    /** Another mod may have replaced a renderer with something that cannot take layers, so this checks first. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        firstPerson = new RaceModel(event.getEntityModels().bakeLayer(location(RaceModel.Pass.BEAST)), RaceModel.Pass.BEAST);
        for (PlayerModelType type : event.getModelTypes()) {
            Object renderer = event.getPlayerRenderer(type);
            if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof PlayerModel) {
                living.addLayer(new RaceLayer(living, event.getEntityModels()));
            }
        }
    }

    /** The race of the player that is being drawn, or null if it should not be visible. */
    public static @Nullable ActiveRace raceOf(AvatarRenderState state) {
        var level = Minecraft.getInstance().level;
        return level != null && ClientConfig.RACE_LOOKS.get() && level.getEntity(state.id) instanceof Player player ? Races.of(player) : null;
    }

    /** The animal form of the player that is being drawn. */
    public static BeastForms.Form beastFormOf(AvatarRenderState state) {
        var level = Minecraft.getInstance().level;
        return level != null && level.getEntity(state.id) instanceof Player player ? ClientRaces.beastForm(player) : BeastForms.Form.NONE;
    }

    private static Identifier fur(String name) {
        return texture("beast/" + name);
    }

    /** Puts a paw over the own hand. */
    public static boolean onRenderArm(RenderArmEvent event) {
        Player player = Minecraft.getInstance().player;
        ActiveRace race = player == null ? null : ClientRaces.resolveOwn(player);
        if (firstPerson != null && race != null && race.element() != null && race.element().fur().isPresent() && ClientConfig.RACE_LOOKS.get()
            && ClientRaces.beastForm(player) != BeastForms.Form.NONE) {
            event.getNodeCollector().submitModelPart(firstPerson.paw(event.getArm()), event.getPoseStack(), RenderTypes.entityCutoutNoCull(fur(race.element().fur().get())),
                event.getPackedLight(), OverlayTexture.NO_OVERLAY, null);
        }
        return false;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        ActiveRace race = state.isInvisible || state.isSpectator ? null : raceOf(state);
        if (race == null) {
            return;
        }
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        race.form().skin().filter(skin -> ClientConfig.RACE_SKIN_COLORS.get()).ifPresent(skin -> collector.order(ORDER).submitModel(this.getParentModel(), state, poseStack,
            RenderTypes.entityTranslucent(texture("skin/" + skin)), light, overlay, -1, null, state.outlineColor, null));
        if (race.element() != null && race.element().fur().isPresent()) {
            collector.order(ORDER).submitModel(this.models.get(RaceModel.Pass.BEAST), state, poseStack, RenderTypes.entityCutoutNoCull(fur(race.element().fur().get())),
                light, overlay, -1, null, state.outlineColor, null);
        }
        if (race.form().looks().isEmpty()) {
            return;
        }
        collector.order(ORDER).submitModel(this.models.get(RaceModel.Pass.SKIN), state, poseStack, RenderTypes.entityCutoutNoCull(state.skin.body().texturePath()), light, overlay, -1, null, state.outlineColor, null);
        collector.order(ORDER).submitModel(this.models.get(RaceModel.Pass.NATURAL), state, poseStack, RenderTypes.entityCutoutNoCull(NATURAL), light, overlay, -1, null, state.outlineColor, null);
        // The last form glows.
        collector.order(ORDER).submitModel(this.models.get(RaceModel.Pass.TINTED), state, poseStack, RenderTypes.entityCutoutNoCull(TINTED),
            race.isFinal() ? LightTexture.FULL_BRIGHT : light, overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay, ARGB.opaque(race.race().color()), null, state.outlineColor, null);
    }
}
