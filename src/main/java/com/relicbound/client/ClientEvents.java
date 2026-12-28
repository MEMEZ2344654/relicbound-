package com.relicbound.client;

import com.relicbound.Relicbound;
import com.relicbound.artifact.ClientArtifacts;
import com.relicbound.client.armor.AccentTint;
import com.relicbound.client.armor.ArmorDesignLayer;
import com.relicbound.client.armor.ArmorModels;
import com.relicbound.client.armor.EmblemTextures;
import com.relicbound.client.model.DungeonMobModels;
import com.relicbound.client.primordial.MoteParticle;
import com.relicbound.client.primordial.PrimordialEffects;
import com.relicbound.client.primordial.PrimordialItemModel;
import com.relicbound.client.primordial.PrimordialTooltip;
import com.relicbound.client.primordial.ShadowTwinRenderer;
import com.relicbound.client.render.ArmorDisplayRenderer;
import com.relicbound.client.render.DropEffects;
import com.relicbound.client.render.NpcRenderer;
import com.relicbound.client.render.OreSenseEffect;
import com.relicbound.client.render.PlayerSoulRenderer;
import com.relicbound.client.render.RaceAura;
import com.relicbound.client.render.RaceLayer;
import com.relicbound.client.screen.FallenOverlay;
import com.relicbound.client.screen.FlightOverlay;
import com.relicbound.client.screen.AbilityOverlay;
import com.relicbound.client.screen.ArmorBenchScreen;
import com.relicbound.client.screen.ArtifactScreen;
import com.relicbound.client.screen.CursedAltarScreen;
import com.relicbound.client.screen.DungeonGateScreen;
import com.relicbound.client.screen.DungeonOverlay;
import com.relicbound.client.screen.JournalScreen;
import com.relicbound.client.screen.NpcScreen;
import com.relicbound.client.screen.ProgressOverlay;
import com.relicbound.client.screen.QuestOverlay;
import com.relicbound.client.screen.RaceSelectionScreen;
import com.relicbound.client.screen.StaminaOverlay;
import com.relicbound.client.screen.RarityMarker;
import com.relicbound.client.screen.RarityTooltip;
import com.relicbound.dungeon.ClientDungeon;
import com.relicbound.entity.ModEntities;
import com.relicbound.mastery.Masteries;
import com.relicbound.menu.ModMenus;
import com.relicbound.npc.ClientNpc;
import com.relicbound.npc.NpcView;
import com.relicbound.primordial.ClientPrimordials;
import com.relicbound.progression.ClientProgress;
import com.relicbound.quest.ClientQuests;
import com.relicbound.race.ClientRaces;
import com.relicbound.soul.ClientFallen;
import com.relicbound.village.ClientVillages;
import com.relicbound.village.VillageInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** Client entry point. Forge only loads this class on clients, which keeps rendering code off dedicated servers. */
@Mod.EventBusSubscriber(modid = Relicbound.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.ARMOR_BENCH.get(), ArmorBenchScreen::new);
            MenuScreens.register(ModMenus.ARTIFACTS.get(), ArtifactScreen::new);
            MenuScreens.register(ModMenus.CURSED_ALTAR.get(), CursedAltarScreen::new);
        });
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ArmorModels.registerLayers(event);
        RaceLayer.registerLayers(event);
        DungeonMobModels.registerLayers(event);
        NpcRenderer.registerLayers(event);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ARMOR_DISPLAY.get(), ArmorDisplayRenderer::new);
        DungeonMobModels.registerRenderers(event);
        event.registerEntityRenderer(ModEntities.SHADOW_TWIN.get(), ShadowTwinRenderer::new);
        event.registerEntityRenderer(ModEntities.PLAYER_SOUL.get(), PlayerSoulRenderer::new);
        event.registerEntityRenderer(ModEntities.VILLAGE_NPC.get(), NpcRenderer::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        ArmorDesignLayer.addLayers(event);
        RaceLayer.addLayers(event);
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        ModKeys.register(event);
        // Runs before item models are read, which is when the tint must be known.
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "armor_accent"), AccentTint.CODEC);
        PrimordialItemModel.register();
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        MoteParticle.register(event);
    }

    @SubscribeEvent
    public static void onAddOverlays(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "armor_ability"), AbilityOverlay::render);
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "progress"), ProgressOverlay::render);
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "dungeon"), DungeonOverlay::render);
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "quest"), QuestOverlay::render);
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "flight"), FlightOverlay::render);
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "stamina"), StaminaOverlay::render);
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "fallen"), FallenOverlay::render);
    }

    @SubscribeEvent
    public static boolean onRenderArm(RenderArmEvent event) {
        return RaceLayer.onRenderArm(event);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        ModKeys.handlePresses();
        EmblemTextures.removeUnused();
        DropEffects.tick();
        OreSenseEffect.tick();
        ClientDungeon.Gate gate = ClientDungeon.takeGate();
        if (gate != null) {
            Minecraft.getInstance().setScreen(new DungeonGateScreen(gate));
        }
        NpcView view = ClientNpc.take();
        if (view != null) {
            NpcScreen.show(view);
        }
        RaceSelectionScreen.update();
        RaceAura.tick();
        FallenOverlay.tick();
        PrimordialEffects.tick();
        List<VillageInfo> villages = ClientVillages.take();
        if (villages != null) {
            Minecraft.getInstance().setScreen(new JournalScreen(villages));
        }
    }

    /** Progress belongs to one world or server and must not show up in the next. */
    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientProgress.clear();
        ClientDungeon.clear();
        ClientArtifacts.clear();
        ClientQuests.clear();
        ClientRaces.clear();
        ClientPrimordials.clear();
        ClientFallen.clear();
        Masteries.clearClient();
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        RarityTooltip.add(event);
        PrimordialTooltip.add(event);
    }

    @SubscribeEvent
    public static void onRegisterDecorations(RegisterItemDecorationsEvent event) {
        // Tags are not loaded yet, so every item gets the marker. It checks for a rarity before drawing.
        ForgeRegistries.ITEMS.forEach(item -> event.register(item, RarityMarker::render));
    }
}
