package com.relicbound;

import com.mojang.logging.LogUtils;
import com.relicbound.affix.AffixEvents;
import com.relicbound.armor.ArmorEvents;
import com.relicbound.armor.ModDataComponents;
import com.relicbound.artifact.ArtifactEvents;
import com.relicbound.block.ModBlocks;
import com.relicbound.command.RelicboundCommand;
import com.relicbound.config.ClientConfig;
import com.relicbound.config.CommonConfig;
import com.relicbound.config.ServerConfig;
import com.relicbound.dungeon.DungeonEvents;
import com.relicbound.entity.ModEntities;
import com.relicbound.item.ModCreativeTabs;
import com.relicbound.item.ModItems;
import com.relicbound.loot.CraftedGear;
import com.relicbound.loot.ModLootFunctions;
import com.relicbound.loot.ModLootModifiers;
import com.relicbound.mastery.MasteryEvents;
import com.relicbound.menu.ModMenus;
import com.relicbound.network.ModNetwork;
import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialEvents;
import com.relicbound.progression.ProgressionEvents;
import com.relicbound.quest.QuestEvents;
import com.relicbound.race.RaceEvents;
import com.relicbound.rarity.RarityTraits;
import com.relicbound.realm.RealmEvents;
import com.relicbound.realm.feature.ModFeatures;
import com.relicbound.soul.SoulEvents;
import com.relicbound.sound.ModSounds;
import com.relicbound.village.VillageEvents;
import com.relicbound.worldgen.ModStructures;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Mod entry point. It only wires the pieces together: each system registers its own content from its own package.
 *
 * <p>This class is loaded on dedicated servers, so it must never reference {@code net.minecraft.client} classes.
 */
@Mod(Relicbound.MOD_ID)
public final class Relicbound {
    /** Must match {@code mod_id} in gradle.properties. */
    public static final String MOD_ID = "relicbound";

    private static final Logger LOGGER = LogUtils.getLogger();

    public Relicbound(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();

        ModDataComponents.register(modBusGroup);
        ModBlocks.register(modBusGroup);
        ModItems.register(modBusGroup);
        ModCreativeTabs.register(modBusGroup);
        ModEntities.register(modBusGroup);
        ModMenus.register(modBusGroup);
        ModSounds.register(modBusGroup);
        ModLootModifiers.register(modBusGroup);
        ModLootFunctions.register(modBusGroup);
        ModStructures.register(modBusGroup);
        ModFeatures.register(modBusGroup);
        ModParticles.register(modBusGroup);
        ModNetwork.register();
        ArmorEvents.register();
        AffixEvents.register();
        RarityTraits.register();
        CraftedGear.register();
        ArtifactEvents.register();
        ProgressionEvents.register();
        DungeonEvents.register();
        QuestEvents.register();
        VillageEvents.register();
        RealmEvents.register();
        RaceEvents.register();
        PrimordialEvents.register();
        SoulEvents.register();
        MasteryEvents.register();

        context.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        context.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);

        FMLCommonSetupEvent.getBus(modBusGroup).addListener(Relicbound::onCommonSetup);
        RegisterCommandsEvent.BUS.addListener(Relicbound::onRegisterCommands);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        if (CommonConfig.LOG_CONTENT_SUMMARY.get()) {
            LOGGER.info("Relicbound loaded {} blocks and {} items", ModBlocks.count(), ModItems.count());
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        RelicboundCommand.register(event.getDispatcher());
    }
}
