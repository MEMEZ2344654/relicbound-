package com.relicbound.client;

import com.relicbound.Relicbound;
import com.relicbound.client.armor.AccentTint;
import com.relicbound.client.armor.ArmorDesignLayer;
import com.relicbound.client.armor.ArmorModels;
import com.relicbound.client.armor.EmblemTextures;
import com.relicbound.client.render.ArmorDisplayRenderer;
import com.relicbound.client.render.DropEffects;
import com.relicbound.client.render.OreSenseEffect;
import com.relicbound.client.screen.AbilityOverlay;
import com.relicbound.client.screen.ArmorBenchScreen;
import com.relicbound.client.screen.ProgressOverlay;
import com.relicbound.client.screen.RarityMarker;
import com.relicbound.client.screen.RarityTooltip;
import com.relicbound.entity.ModEntities;
import com.relicbound.menu.ModMenus;
import com.relicbound.progression.ClientProgress;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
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

/** Client entry point. Forge only loads this class on clients, which keeps rendering code off dedicated servers. */
@Mod.EventBusSubscriber(modid = Relicbound.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.ARMOR_BENCH.get(), ArmorBenchScreen::new));
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ArmorModels.registerLayers(event);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ARMOR_DISPLAY.get(), ArmorDisplayRenderer::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        ArmorDesignLayer.addLayers(event);
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        ModKeys.register(event);
        // Runs before item models are read, which is when the tint must be known.
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "armor_accent"), AccentTint.CODEC);
    }

    @SubscribeEvent
    public static void onAddOverlays(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "armor_ability"), AbilityOverlay::render);
        event.getLayeredDraw().add(ForgeLayeredDraw.PRE_SLEEP_STACK,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "progress"), ProgressOverlay::render);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        ModKeys.handlePresses();
        EmblemTextures.removeUnused();
        DropEffects.tick();
        OreSenseEffect.tick();
    }

    /** Progress belongs to one world or server and must not show up in the next. */
    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientProgress.clear();
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        RarityTooltip.add(event);
    }

    @SubscribeEvent
    public static void onRegisterDecorations(RegisterItemDecorationsEvent event) {
        // Tags are not loaded yet, so every item gets the marker. It checks for a rarity before drawing.
        ForgeRegistries.ITEMS.forEach(item -> event.register(item, RarityMarker::render));
    }
}
