package com.relicbound.client.model;

import com.relicbound.Relicbound;
import com.relicbound.client.render.DungeonMobRenderer;
import com.relicbound.entity.ModEntities;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.EntityRenderersEvent;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Connects every dungeon mob with its shape, its movement and its texture. */
public final class DungeonMobModels {
    private record Look<T extends Mob>(String name, Supplier<EntityType<T>> type, Supplier<LayerDefinition> mesh,
                                       Function<ModelPart, EntityModel<DungeonMobRenderState>> model, float shadow) {
        private ModelLayerLocation layer() {
            return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "mob/" + this.name), "main");
        }

        private void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(this.type.get(), context ->
                new DungeonMobRenderer<>(context, this.model.apply(context.bakeLayer(this.layer())), this.shadow, this.name));
        }
    }

    private static final List<Look<?>> LOOKS = List.of(
        new Look<>("cryptbound", ModEntities.CRYPTBOUND, DungeonMeshes::cryptbound, root -> humanoid(root, 1.0F), 0.5F),
        new Look<>("wailing_shade", ModEntities.WAILING_SHADE, DungeonMeshes::wailingShade,
            root -> new HumanoidMobModel(root, RenderTypes::entityTranslucent, 1.0F), 0.3F),
        new Look<>("slagling", ModEntities.SLAGLING, DungeonMeshes::slagling, SlaglingModel::new, 0.45F),
        new Look<>("forge_sentinel", ModEntities.FORGE_SENTINEL, DungeonMeshes::forgeSentinel, root -> humanoid(root, 0.8F), 0.9F),
        new Look<>("rune_acolyte", ModEntities.RUNE_ACOLYTE, DungeonMeshes::runeAcolyte, root -> humanoid(root, 0.6F), 0.5F),
        new Look<>("living_tome", ModEntities.LIVING_TOME, DungeonMeshes::livingTome, TomeModel::new, 0.3F),
        new Look<>("gravelord", ModEntities.GRAVELORD, DungeonMeshes::gravelord, root -> humanoid(root, 0.7F), 0.9F),
        new Look<>("cinderforge_colossus", ModEntities.CINDERFORGE_COLOSSUS, DungeonMeshes::cinderforgeColossus, root -> humanoid(root, 0.6F), 1.5F),
        new Look<>("hollow_archmage", ModEntities.HOLLOW_ARCHMAGE, DungeonMeshes::hollowArchmage, root -> humanoid(root, 0.4F), 0.7F),
        new Look<>("bloodthorn_tyrant", ModEntities.BLOODTHORN_TYRANT, DungeonMeshes::bloodthornTyrant, root -> humanoid(root, 0.75F), 1.1F),
        new Look<>("abyssal_watcher", ModEntities.ABYSSAL_WATCHER, DungeonMeshes::abyssalWatcher, WatcherModel::new, 1.0F),
        new Look<>("mosshorn", ModEntities.MOSSHORN, DungeonMeshes::mosshorn, root -> new BeastModel(root, 0.7F), 1.0F),
        new Look<>("gloamstalker", ModEntities.GLOAMSTALKER, DungeonMeshes::gloamstalker, root -> new BeastModel(root, 1.0F), 0.6F),
        new Look<>("sporeling", ModEntities.SPORELING, DungeonMeshes::sporeling, root -> humanoid(root, 1.2F), 0.4F),
        new Look<>("skyray", ModEntities.SKYRAY, DungeonMeshes::skyray, FlyerModel::new, 0.8F),
        new Look<>("gale_sprite", ModEntities.GALE_SPRITE, DungeonMeshes::galeSprite, root -> new HumanoidMobModel(root, RenderTypes::entityTranslucent, 1.0F), 0.3F),
        new Look<>("stormguard", ModEntities.STORMGUARD, DungeonMeshes::stormguard, root -> humanoid(root, 0.8F), 0.7F),
        new Look<>("umbral_husk", ModEntities.UMBRAL_HUSK, DungeonMeshes::umbralHusk, root -> humanoid(root, 0.9F), 0.5F),
        new Look<>("void_maw", ModEntities.VOID_MAW, DungeonMeshes::voidMaw, FlyerModel::new, 0.6F),
        new Look<>("riftwalker", ModEntities.RIFTWALKER, DungeonMeshes::riftwalker, root -> humanoid(root, 0.6F), 0.5F),
        new Look<>("rootfather", ModEntities.ROOTFATHER, DungeonMeshes::rootfather, root -> humanoid(root, 0.6F), 1.6F),
        new Look<>("tempest_herald", ModEntities.TEMPEST_HERALD, DungeonMeshes::tempestHerald, root -> humanoid(root, 0.4F), 1.0F),
        new Look<>("the_unmade", ModEntities.THE_UNMADE, DungeonMeshes::theUnmade, root -> humanoid(root, 0.6F), 1.2F));

    private DungeonMobModels() {
    }

    private static HumanoidMobModel humanoid(ModelPart root, float stride) {
        return new HumanoidMobModel(root, RenderTypes::entityCutoutNoCull, stride);
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LOOKS.forEach(look -> event.registerLayerDefinition(look.layer(), look.mesh));
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        LOOKS.forEach(look -> look.register(event));
        event.registerEntityRenderer(ModEntities.MAGIC_BOLT.get(), context -> new ThrownItemRenderer<>(context, 1.4F, true));
    }
}
