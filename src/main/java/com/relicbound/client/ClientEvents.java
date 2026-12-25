package com.relicbound.client;

import com.relicbound.Relicbound;
import com.relicbound.client.armor.AccentTint;
import com.relicbound.client.armor.ArmorDesignLayer;
import com.relicbound.client.armor.ArmorModels;
import com.relicbound.client.armor.EmblemTextures;
import com.relicbound.client.render.ArmorDisplayRenderer;
import com.relicbound.client.screen.AbilityOverlay;
import com.relicbound.client.screen.ArmorBenchScreen;
import com.relicbound.entity.ModEntities;
import com.relicbound.menu.ModMenus;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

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
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        ModKeys.handlePresses();
        EmblemTextures.removeUnused();
    }
}
