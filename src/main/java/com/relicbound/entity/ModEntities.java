package com.relicbound.entity;

import com.relicbound.Relicbound;
import com.relicbound.boss.AbyssalWatcher;
import com.relicbound.boss.BloodthornTyrant;
import com.relicbound.boss.CinderforgeColossus;
import com.relicbound.boss.Gravelord;
import com.relicbound.boss.HollowArchmage;
import com.relicbound.boss.Rootfather;
import com.relicbound.boss.TempestHerald;
import com.relicbound.boss.TheUnmade;
import com.relicbound.npc.VillageNpc;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.relicbound.soul.PlayerSoul;

/** Every entity added by the mod. */
public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Relicbound.MOD_ID);

    public static final RegistryObject<EntityType<ArmorDisplay>> ARMOR_DISPLAY = ENTITIES.register("armor_display",
        () -> EntityType.Builder.<ArmorDisplay>of(ArmorDisplay::new, MobCategory.MISC)
            .noLootTable()
            .sized(0.5F, 1.975F)
            .eyeHeight(1.7775F)
            .clientTrackingRange(10)
            .build(ENTITIES.key("armor_display")));

    public static final RegistryObject<EntityType<MagicBolt>> MAGIC_BOLT = ENTITIES.register("magic_bolt",
        () -> EntityType.Builder.<MagicBolt>of(MagicBolt::new, MobCategory.MISC)
            .noLootTable()
            .noSave()
            .sized(0.5F, 0.5F)
            .clientTrackingRange(6)
            .updateInterval(2)
            .build(ENTITIES.key("magic_bolt")));

    // Mobs of the dungeons.
    public static final RegistryObject<EntityType<Cryptbound>> CRYPTBOUND = monster("cryptbound", Cryptbound::new, 0.7F, 2.1F, 1.85F, false);
    public static final RegistryObject<EntityType<WailingShade>> WAILING_SHADE = monster("wailing_shade", WailingShade::new, 0.7F, 1.8F, 1.5F, false);
    public static final RegistryObject<EntityType<Slagling>> SLAGLING = monster("slagling", Slagling::new, 0.8F, 0.8F, 0.55F, true);
    public static final RegistryObject<EntityType<ForgeSentinel>> FORGE_SENTINEL = monster("forge_sentinel", ForgeSentinel::new, 1.2F, 2.4F, 2.0F, true);
    public static final RegistryObject<EntityType<RuneAcolyte>> RUNE_ACOLYTE = monster("rune_acolyte", RuneAcolyte::new, 0.6F, 2.0F, 1.75F, false);
    public static final RegistryObject<EntityType<LivingTome>> LIVING_TOME = monster("living_tome", LivingTome::new, 0.7F, 0.7F, 0.4F, false);

    // Bosses.
    public static final RegistryObject<EntityType<Gravelord>> GRAVELORD = monster("gravelord", Gravelord::new, 1.3F, 3.3F, 2.9F, true);
    public static final RegistryObject<EntityType<CinderforgeColossus>> CINDERFORGE_COLOSSUS = monster("cinderforge_colossus", CinderforgeColossus::new, 2.0F, 3.4F, 2.7F, true);
    public static final RegistryObject<EntityType<HollowArchmage>> HOLLOW_ARCHMAGE = monster("hollow_archmage", HollowArchmage::new, 1.0F, 3.0F, 2.6F, true);
    public static final RegistryObject<EntityType<BloodthornTyrant>> BLOODTHORN_TYRANT = monster("bloodthorn_tyrant", BloodthornTyrant::new, 1.5F, 3.0F, 2.6F, true);
    public static final RegistryObject<EntityType<AbyssalWatcher>> ABYSSAL_WATCHER = monster("abyssal_watcher", AbyssalWatcher::new, 1.9F, 1.9F, 0.95F, true);

    // Creatures of the realms.
    public static final RegistryObject<EntityType<Mosshorn>> MOSSHORN = ENTITIES.register("mosshorn",
        () -> EntityType.Builder.<Mosshorn>of(Mosshorn::new, MobCategory.CREATURE).sized(1.5F, 1.8F).clientTrackingRange(10).build(ENTITIES.key("mosshorn")));
    public static final RegistryObject<EntityType<Skyray>> SKYRAY = ENTITIES.register("skyray",
        () -> EntityType.Builder.<Skyray>of(Skyray::new, MobCategory.CREATURE).sized(1.6F, 0.6F).clientTrackingRange(10).build(ENTITIES.key("skyray")));
    public static final RegistryObject<EntityType<Gloamstalker>> GLOAMSTALKER = monster("gloamstalker", Gloamstalker::new, 1.0F, 1.1F, 0.9F, false);
    public static final RegistryObject<EntityType<Sporeling>> SPORELING = monster("sporeling", Sporeling::new, 0.6F, 1.1F, 0.75F, false);
    public static final RegistryObject<EntityType<GaleSprite>> GALE_SPRITE = monster("gale_sprite", GaleSprite::new, 0.7F, 1.3F, 0.95F, false);
    public static final RegistryObject<EntityType<Stormguard>> STORMGUARD = monster("stormguard", Stormguard::new, 0.9F, 2.5F, 2.15F, false);
    public static final RegistryObject<EntityType<UmbralHusk>> UMBRAL_HUSK = monster("umbral_husk", UmbralHusk::new, 0.7F, 2.3F, 2.0F, false);
    public static final RegistryObject<EntityType<VoidMaw>> VOID_MAW = monster("void_maw", VoidMaw::new, 1.1F, 1.1F, 0.6F, true);
    public static final RegistryObject<EntityType<Riftwalker>> RIFTWALKER = monster("riftwalker", Riftwalker::new, 0.7F, 2.4F, 2.1F, false);

    /** Appears only in the trial of Dark, and never stays. */
    public static final RegistryObject<EntityType<ShadowTwin>> SHADOW_TWIN = ENTITIES.register("shadow_twin",
        () -> EntityType.Builder.<ShadowTwin>of(ShadowTwin::new, MobCategory.MISC).noLootTable().noSave().sized(0.6F, 1.8F).eyeHeight(1.62F).fireImmune().clientTrackingRange(10)
            .build(ENTITIES.key("shadow_twin")));

    // The rulers of the realms.
    public static final RegistryObject<EntityType<Rootfather>> ROOTFATHER = monster("rootfather", Rootfather::new, 2.2F, 4.4F, 3.6F, true);
    public static final RegistryObject<EntityType<TempestHerald>> TEMPEST_HERALD = monster("tempest_herald", TempestHerald::new, 1.2F, 3.4F, 3.0F, true);
    public static final RegistryObject<EntityType<TheUnmade>> THE_UNMADE = monster("the_unmade", TheUnmade::new, 1.6F, 4.0F, 3.5F, true);

    /** Marks the place where a player died. */
    public static final RegistryObject<EntityType<PlayerSoul>> PLAYER_SOUL = ENTITIES.register("player_soul",
        () -> EntityType.Builder.<PlayerSoul>of(PlayerSoul::new, MobCategory.MISC).noLootTable().sized(0.8F, 0.8F).fireImmune().clientTrackingRange(10).updateInterval(20)
            .build(ENTITIES.key("player_soul")));

    /** All people the mod adds. What they do depends on their profession. */
    public static final RegistryObject<EntityType<VillageNpc>> VILLAGE_NPC = ENTITIES.register("village_npc",
        () -> EntityType.Builder.<VillageNpc>of(VillageNpc::new, MobCategory.MISC)
            .noLootTable()
            .sized(0.6F, 1.9F)
            .eyeHeight(1.68F)
            .clientTrackingRange(10)
            .build(ENTITIES.key("village_npc")));

    private ModEntities() {
    }

    public static void register(BusGroup modBusGroup) {
        ENTITIES.register(modBusGroup);
        EntityAttributeCreationEvent.BUS.addListener(ModEntities::addAttributes);
    }

    private static void addAttributes(EntityAttributeCreationEvent event) {
        event.put(ARMOR_DISPLAY.get(), ArmorStand.createAttributes().build());
        event.put(CRYPTBOUND.get(), Cryptbound.createAttributes().build());
        event.put(WAILING_SHADE.get(), WailingShade.createAttributes().build());
        event.put(SLAGLING.get(), Slagling.createAttributes().build());
        event.put(FORGE_SENTINEL.get(), ForgeSentinel.createAttributes().build());
        event.put(RUNE_ACOLYTE.get(), RuneAcolyte.createAttributes().build());
        event.put(LIVING_TOME.get(), LivingTome.createAttributes().build());
        event.put(GRAVELORD.get(), Gravelord.createAttributes().build());
        event.put(CINDERFORGE_COLOSSUS.get(), CinderforgeColossus.createAttributes().build());
        event.put(HOLLOW_ARCHMAGE.get(), HollowArchmage.createAttributes().build());
        event.put(BLOODTHORN_TYRANT.get(), BloodthornTyrant.createAttributes().build());
        event.put(VILLAGE_NPC.get(), VillageNpc.createAttributes().build());
        event.put(ABYSSAL_WATCHER.get(), AbyssalWatcher.createAttributes().build());
        event.put(MOSSHORN.get(), Mosshorn.createAttributes().build());
        event.put(SKYRAY.get(), Skyray.createAttributes().build());
        event.put(GLOAMSTALKER.get(), Gloamstalker.createAttributes().build());
        event.put(SPORELING.get(), Sporeling.createAttributes().build());
        event.put(GALE_SPRITE.get(), GaleSprite.createAttributes().build());
        event.put(STORMGUARD.get(), Stormguard.createAttributes().build());
        event.put(UMBRAL_HUSK.get(), UmbralHusk.createAttributes().build());
        event.put(SHADOW_TWIN.get(), ShadowTwin.createAttributes().build());
        event.put(VOID_MAW.get(), VoidMaw.createAttributes().build());
        event.put(RIFTWALKER.get(), Riftwalker.createAttributes().build());
        event.put(ROOTFATHER.get(), Rootfather.createAttributes().build());
        event.put(TEMPEST_HERALD.get(), TempestHerald.createAttributes().build());
        event.put(THE_UNMADE.get(), TheUnmade.createAttributes().build());
    }

    private static <T extends Monster> RegistryObject<EntityType<T>> monster(
        String name, EntityType.EntityFactory<T> factory, float width, float height, float eyeHeight, boolean fireImmune
    ) {
        return ENTITIES.register(name, () -> {
            EntityType.Builder<T> builder = EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height).eyeHeight(eyeHeight).clientTrackingRange(10);
            return (fireImmune ? builder.fireImmune() : builder).build(ENTITIES.key(name));
        });
    }
}
