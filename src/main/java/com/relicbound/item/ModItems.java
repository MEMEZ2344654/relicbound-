package com.relicbound.item;

import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorSet;
import com.relicbound.armor.ArmorSets;
import com.relicbound.artifact.Artifact;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.Artifacts;
import com.relicbound.dungeon.DungeonDifficulty;
import com.relicbound.entity.ModEntities;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialItem;
import com.relicbound.realm.Realm;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import com.relicbound.soul.ResurrectionItem;
import com.relicbound.soul.SoulLanternItem;
import com.relicbound.soul.SpiritCrystalItem;

/** Every item added by the mod, including the items that place blocks. */
public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Relicbound.MOD_ID);

    public static final RegistryObject<Item> RUNESTEEL_BLEND = register("runesteel_blend", Item::new);
    public static final RegistryObject<Item> RUNESTEEL_INGOT = register("runesteel_ingot", Item::new);

    /** Materials special to one armor set each. */
    public static final RegistryObject<Item> RUNE_PLATE = register("rune_plate", Item::new);
    public static final RegistryObject<Item> EMBER_CORE = register("ember_core", properties -> new Item(properties.fireResistant()));
    public static final RegistryObject<Item> TIDE_PEARL = register("tide_pearl", Item::new);
    public static final RegistryObject<Item> STORM_SHARD = register("storm_shard", Item::new);
    public static final RegistryObject<Item> VOID_ESSENCE = register("void_essence", Item::new);

    public static final RegistryObject<FateRuneItem> FATE_RUNE = register("fate_rune", FateRuneItem::new);

    public static final RegistryObject<ArmorBoxItem> ARMOR_BOX = register("armor_box", ArmorBoxItem::new);

    /** Open dungeons at a gate, one key per difficulty. */
    public static final RegistryObject<DungeonKeyItem> RUSTED_KEY = register("rusted_key", properties -> new DungeonKeyItem(DungeonDifficulty.NORMAL, properties));
    public static final RegistryObject<DungeonKeyItem> RUNED_KEY = register("runed_key", properties -> new DungeonKeyItem(DungeonDifficulty.HEROIC, properties));
    public static final RegistryObject<DungeonKeyItem> NIGHTMARE_KEY = register("nightmare_key", properties -> new DungeonKeyItem(DungeonDifficulty.NIGHTMARE, properties.fireResistant()));
    public static final RegistryObject<VaultKeyItem> VAULT_KEY = register("vault_key", VaultKeyItem::new);

    /** Each comes from one boss only. */
    public static final RegistryObject<BossWeaponItem> GRAVEBREAKER = register("gravebreaker",
        properties -> new BossWeaponItem("soul_reap", properties.sword(ToolMaterial.DIAMOND, 4.5F, -2.7F)));
    public static final RegistryObject<BossWeaponItem> CINDERMAUL = register("cindermaul",
        properties -> new BossWeaponItem("molten_wave", properties.axe(ToolMaterial.NETHERITE, 6.0F, -3.1F).fireResistant()));
    public static final RegistryObject<BossWeaponItem> HOLLOW_SCEPTER = register("hollow_scepter",
        properties -> new BossWeaponItem("arcane_lance", properties.sword(ToolMaterial.NETHERITE, 2.0F, -2.1F).fireResistant()));

    public static final RegistryObject<SpawnEggItem> CRYPTBOUND_SPAWN_EGG = spawnEgg("cryptbound", ModEntities.CRYPTBOUND);
    public static final RegistryObject<SpawnEggItem> WAILING_SHADE_SPAWN_EGG = spawnEgg("wailing_shade", ModEntities.WAILING_SHADE);
    public static final RegistryObject<SpawnEggItem> SLAGLING_SPAWN_EGG = spawnEgg("slagling", ModEntities.SLAGLING);
    public static final RegistryObject<SpawnEggItem> FORGE_SENTINEL_SPAWN_EGG = spawnEgg("forge_sentinel", ModEntities.FORGE_SENTINEL);
    public static final RegistryObject<SpawnEggItem> RUNE_ACOLYTE_SPAWN_EGG = spawnEgg("rune_acolyte", ModEntities.RUNE_ACOLYTE);
    public static final RegistryObject<SpawnEggItem> LIVING_TOME_SPAWN_EGG = spawnEgg("living_tome", ModEntities.LIVING_TOME);
    public static final RegistryObject<SpawnEggItem> GRAVELORD_SPAWN_EGG = spawnEgg("gravelord", ModEntities.GRAVELORD);
    public static final RegistryObject<SpawnEggItem> CINDERFORGE_COLOSSUS_SPAWN_EGG = spawnEgg("cinderforge_colossus", ModEntities.CINDERFORGE_COLOSSUS);
    public static final RegistryObject<SpawnEggItem> HOLLOW_ARCHMAGE_SPAWN_EGG = spawnEgg("hollow_archmage", ModEntities.HOLLOW_ARCHMAGE);

    public static final RegistryObject<SpawnEggItem> BLOODTHORN_TYRANT_SPAWN_EGG = spawnEgg("bloodthorn_tyrant", ModEntities.BLOODTHORN_TYRANT);
    public static final RegistryObject<SpawnEggItem> ABYSSAL_WATCHER_SPAWN_EGG = spawnEgg("abyssal_watcher", ModEntities.ABYSSAL_WATCHER);

    public static final RegistryObject<Item> CURSED_SHARD = register("cursed_shard", Item::new);
    /** Only the bosses of cursed shrines drop it. */
    public static final RegistryObject<Item> CURSED_HEART = register("cursed_heart", properties -> new Item(properties.fireResistant()));
    public static final RegistryObject<WhisperingCompassItem> WHISPERING_COMPASS = register("whispering_compass",
        properties -> new WhisperingCompassItem(properties.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

    /** Unique rewards of NPCs. */
    public static final RegistryObject<HomewardBellItem> HOMEWARD_BELL = register("homeward_bell", HomewardBellItem::new);
    public static final RegistryObject<HoningStoneItem> HONING_STONE = register("honing_stone", HoningStoneItem::new);
    public static final RegistryObject<HuntersHornItem> HUNTERS_HORN = register("hunters_horn", HuntersHornItem::new);
    public static final RegistryObject<ScrollOfInsightItem> SCROLL_OF_INSIGHT = register("scroll_of_insight", ScrollOfInsightItem::new);
    /** Makes everything cheaper while it is carried. */
    public static final RegistryObject<HintItem> LUCKY_COIN = register("lucky_coin", properties -> new HintItem(properties.stacksTo(1)));
    public static final RegistryObject<SettlementCharterItem> SETTLEMENT_CHARTER = register("settlement_charter", SettlementCharterItem::new);
    /** Given out for deliveries. */
    public static final RegistryObject<HintItem> SEALED_PARCEL = register("sealed_parcel", HintItem::new);
    public static final RegistryObject<SpawnEggItem> VILLAGE_NPC_SPAWN_EGG = spawnEgg("village_npc", ModEntities.VILLAGE_NPC);

    /** Open portals to the realms. */
    public static final RegistryObject<SigilItem> GLOAM_SIGIL = register("gloam_sigil", properties -> new SigilItem(Realm.GLOAMWILD, properties));
    public static final RegistryObject<SigilItem> SKY_SIGIL = register("sky_sigil", properties -> new SigilItem(Realm.SKYREACH, properties));
    public static final RegistryObject<SigilItem> UMBRAL_SIGIL = register("umbral_sigil", properties -> new SigilItem(Realm.UMBRAL_EXPANSE, properties));

    /** The metals of the realms. */
    public static final RegistryObject<Item> RAW_VERDITE = register("raw_verdite", Item::new);
    public static final RegistryObject<Item> VERDITE_INGOT = register("verdite_ingot", Item::new);
    public static final RegistryObject<Item> RAW_ZEPHYRITE = register("raw_zephyrite", Item::new);
    public static final RegistryObject<Item> ZEPHYRITE_INGOT = register("zephyrite_ingot", Item::new);
    public static final RegistryObject<Item> RAW_UMBRITE = register("raw_umbrite", properties -> new Item(properties.fireResistant()));
    public static final RegistryObject<Item> UMBRITE_INGOT = register("umbrite_ingot", properties -> new Item(properties.fireResistant()));

    /** Dropped by creatures of the realms. */
    public static final RegistryObject<Item> GLOAM_SPORES = register("gloam_spores", Item::new);
    public static final RegistryObject<Item> GALE_FEATHER = register("gale_feather", Item::new);
    public static final RegistryObject<Item> UMBRAL_DUST = register("umbral_dust", properties -> new Item(properties.fireResistant()));

    /** Wake the rulers of the realms. */
    public static final RegistryObject<HintItem> ELDER_SEED = register("elder_seed", HintItem::new);
    public static final RegistryObject<HintItem> STORM_IDOL = register("storm_idol", HintItem::new);
    public static final RegistryObject<HintItem> VOID_EFFIGY = register("void_effigy", properties -> new HintItem(properties.fireResistant()));

    /** Only the rulers of the realms drop these. */
    public static final RegistryObject<Item> WILDHEART = register("wildheart", properties -> new Item(properties.fireResistant()));
    public static final RegistryObject<Item> TEMPEST_CORE = register("tempest_core", properties -> new Item(properties.fireResistant()));
    public static final RegistryObject<Item> UNMADE_FRAGMENT = register("unmade_fragment", properties -> new Item(properties.fireResistant()));

    public static final RegistryObject<BossWeaponItem> ROOTREAVER = register("rootreaver",
        properties -> new BossWeaponItem("root_snare", properties.axe(ToolMaterial.NETHERITE, 7.0F, -3.0F).fireResistant()));
    public static final RegistryObject<BossWeaponItem> TEMPEST_PIKE = register("tempest_pike",
        properties -> new BossWeaponItem("gale_dash", properties.sword(ToolMaterial.NETHERITE, 4.0F, -2.2F).fireResistant()));
    public static final RegistryObject<BossWeaponItem> WORLDSUNDER = register("worldsunder",
        properties -> new BossWeaponItem("void_rend", properties.sword(ToolMaterial.NETHERITE, 7.5F, -2.6F).fireResistant()));

    /** Races need these to evolve. */
    public static final RegistryObject<Item> WILD_ESSENCE = register("wild_essence", Item::new);
    public static final RegistryObject<Item> FEY_ESSENCE = register("fey_essence", Item::new);
    public static final RegistryObject<Item> FLAME_ESSENCE = register("flame_essence", properties -> new Item(properties.fireResistant()));
    public static final RegistryObject<Item> LIGHT_ESSENCE = register("light_essence", Item::new);
    public static final RegistryObject<Item> NIGHT_ESSENCE = register("night_essence", Item::new);
    public static final RegistryObject<Item> ASCENSION_CORE = register("ascension_core",
        properties -> new Item(properties.fireResistant().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

    /** Kinds of weapons that Minecraft does not have. */
    public static final RegistryObject<Item> RUNESTEEL_GREATSWORD = register("runesteel_greatsword", properties -> new Item(properties.sword(ToolMaterial.IRON, 5.5F, -3.0F)));
    public static final RegistryObject<Item> ZEPHYRITE_GREATSWORD = register("zephyrite_greatsword", properties -> new Item(properties.sword(ToolMaterial.DIAMOND, 5.5F, -3.0F)));
    public static final RegistryObject<Item> UMBRITE_GREATSWORD = register("umbrite_greatsword", properties -> new Item(properties.sword(ToolMaterial.NETHERITE, 5.5F, -3.0F).fireResistant()));
    public static final RegistryObject<Item> RUNESTEEL_GREAT_AXE = register("runesteel_great_axe", properties -> new Item(properties.axe(ToolMaterial.IRON, 8.0F, -3.25F)));
    public static final RegistryObject<Item> ZEPHYRITE_GREAT_AXE = register("zephyrite_great_axe", properties -> new Item(properties.axe(ToolMaterial.DIAMOND, 8.0F, -3.25F)));
    public static final RegistryObject<Item> UMBRITE_GREAT_AXE = register("umbrite_great_axe", properties -> new Item(properties.axe(ToolMaterial.NETHERITE, 8.0F, -3.25F).fireResistant()));
    public static final RegistryObject<Item> RUNESTEEL_HAMMER = register("runesteel_hammer", properties -> new Item(properties.axe(ToolMaterial.IRON, 7.0F, -3.15F)));
    public static final RegistryObject<Item> ZEPHYRITE_HAMMER = register("zephyrite_hammer", properties -> new Item(properties.axe(ToolMaterial.DIAMOND, 7.0F, -3.15F)));
    public static final RegistryObject<Item> UMBRITE_HAMMER = register("umbrite_hammer", properties -> new Item(properties.axe(ToolMaterial.NETHERITE, 7.0F, -3.15F).fireResistant()));
    public static final RegistryObject<Item> RUNESTEEL_SCYTHE = register("runesteel_scythe", properties -> new Item(properties.sword(ToolMaterial.IRON, 4.5F, -2.75F)));
    public static final RegistryObject<Item> ZEPHYRITE_SCYTHE = register("zephyrite_scythe", properties -> new Item(properties.sword(ToolMaterial.DIAMOND, 4.5F, -2.75F)));
    public static final RegistryObject<Item> UMBRITE_SCYTHE = register("umbrite_scythe", properties -> new Item(properties.sword(ToolMaterial.NETHERITE, 4.5F, -2.75F).fireResistant()));
    public static final RegistryObject<Item> RUNESTEEL_STAFF = register("runesteel_staff", properties -> new Item(properties.sword(ToolMaterial.IRON, 2.0F, -2.3F)));
    public static final RegistryObject<Item> ZEPHYRITE_STAFF = register("zephyrite_staff", properties -> new Item(properties.sword(ToolMaterial.DIAMOND, 2.0F, -2.3F)));
    public static final RegistryObject<Item> UMBRITE_STAFF = register("umbrite_staff", properties -> new Item(properties.sword(ToolMaterial.NETHERITE, 2.0F, -2.3F).fireResistant()));
    public static final RegistryObject<Item> RUNESTEEL_DAGGER = register("runesteel_dagger", properties -> new Item(properties.sword(ToolMaterial.IRON, 1.0F, -1.5F)));
    public static final RegistryObject<Item> ZEPHYRITE_DAGGER = register("zephyrite_dagger", properties -> new Item(properties.sword(ToolMaterial.DIAMOND, 1.0F, -1.5F)));
    public static final RegistryObject<Item> UMBRITE_DAGGER = register("umbrite_dagger", properties -> new Item(properties.sword(ToolMaterial.NETHERITE, 1.0F, -1.5F).fireResistant()));

    /** Bring back players and their souls. */
    public static final RegistryObject<HintItem> SOUL_FRAGMENT = register("soul_fragment", HintItem::new);
    public static final RegistryObject<ResurrectionItem> LESSER_RESURRECTION_SCROLL = register("lesser_resurrection_scroll",
        properties -> new ResurrectionItem(ResurrectionItem.Kind.LESSER_SCROLL, properties.stacksTo(16)));
    public static final RegistryObject<ResurrectionItem> RESURRECTION_SCROLL = register("resurrection_scroll",
        properties -> new ResurrectionItem(ResurrectionItem.Kind.SCROLL, properties.stacksTo(16)));
    public static final RegistryObject<SpiritCrystalItem> SPIRIT_CRYSTAL = register("spirit_crystal", properties -> new SpiritCrystalItem(properties.stacksTo(16)));
    public static final RegistryObject<ResurrectionItem> PHOENIX_FEATHER = register("phoenix_feather",
        properties -> new ResurrectionItem(ResurrectionItem.Kind.PHOENIX_FEATHER, properties.stacksTo(16).fireResistant()));
    public static final RegistryObject<ResurrectionItem> ETERNAL_SOULSTONE = register("eternal_soulstone",
        properties -> new ResurrectionItem(ResurrectionItem.Kind.ETERNAL_SOULSTONE, properties.stacksTo(1).fireResistant()));
    public static final RegistryObject<ResurrectionItem> DIVINE_RESURRECTION_TOTEM = register("divine_resurrection_totem",
        properties -> new ResurrectionItem(ResurrectionItem.Kind.DIVINE_TOTEM, properties.stacksTo(1).fireResistant()));
    public static final RegistryObject<SoulLanternItem> SOUL_LANTERN = register("soul_lantern", SoulLanternItem::new);

    public static final RegistryObject<SpawnEggItem> MOSSHORN_SPAWN_EGG = spawnEgg("mosshorn", ModEntities.MOSSHORN);
    public static final RegistryObject<SpawnEggItem> GLOAMSTALKER_SPAWN_EGG = spawnEgg("gloamstalker", ModEntities.GLOAMSTALKER);
    public static final RegistryObject<SpawnEggItem> SPORELING_SPAWN_EGG = spawnEgg("sporeling", ModEntities.SPORELING);
    public static final RegistryObject<SpawnEggItem> SKYRAY_SPAWN_EGG = spawnEgg("skyray", ModEntities.SKYRAY);
    public static final RegistryObject<SpawnEggItem> GALE_SPRITE_SPAWN_EGG = spawnEgg("gale_sprite", ModEntities.GALE_SPRITE);
    public static final RegistryObject<SpawnEggItem> STORMGUARD_SPAWN_EGG = spawnEgg("stormguard", ModEntities.STORMGUARD);
    public static final RegistryObject<SpawnEggItem> UMBRAL_HUSK_SPAWN_EGG = spawnEgg("umbral_husk", ModEntities.UMBRAL_HUSK);
    public static final RegistryObject<SpawnEggItem> VOID_MAW_SPAWN_EGG = spawnEgg("void_maw", ModEntities.VOID_MAW);
    public static final RegistryObject<SpawnEggItem> RIFTWALKER_SPAWN_EGG = spawnEgg("riftwalker", ModEntities.RIFTWALKER);
    public static final RegistryObject<SpawnEggItem> ROOTFATHER_SPAWN_EGG = spawnEgg("rootfather", ModEntities.ROOTFATHER);
    public static final RegistryObject<SpawnEggItem> TEMPEST_HERALD_SPAWN_EGG = spawnEgg("tempest_herald", ModEntities.TEMPEST_HERALD);
    public static final RegistryObject<SpawnEggItem> THE_UNMADE_SPAWN_EGG = spawnEgg("the_unmade", ModEntities.THE_UNMADE);

    private static final Map<Artifact, RegistryObject<ArtifactItem>> ARTIFACTS = new LinkedHashMap<>();

    static {
        for (Artifact artifact : Artifacts.ALL) {
            ARTIFACTS.put(artifact, register(artifact.name(), properties -> new ArtifactItem(artifact, properties)));
        }
    }

    private static final Map<PrimordialElement, RegistryObject<PrimordialItem>> PRIMORDIALS = new EnumMap<>(PrimordialElement.class);

    static {
        for (PrimordialElement element : PrimordialElement.values()) {
            PRIMORDIALS.put(element, register(element.itemName(), properties -> new PrimordialItem(element, properties)));
        }
    }

    private static final Map<ArmorSet, Map<ArmorType, RegistryObject<ArmorPieceItem>>> ARMOR = new LinkedHashMap<>();

    static {
        for (ArmorSet set : ArmorSets.ALL) {
            Map<ArmorType, RegistryObject<ArmorPieceItem>> pieces = new EnumMap<>(ArmorType.class);
            for (ArmorType type : ArmorSet.PIECES) {
                pieces.put(type, register(set.name() + "_" + type.getName(), properties -> new ArmorPieceItem(set, type, properties)));
            }
            ARMOR.put(set, pieces);
        }
    }

    private ModItems() {
    }

    public static void register(BusGroup modBusGroup) {
        ITEMS.register(modBusGroup);
    }

    public static int count() {
        return ITEMS.getEntries().size();
    }

    /** All items in registration order. */
    static Collection<RegistryObject<Item>> all() {
        return ITEMS.getEntries();
    }

    public static ArmorPieceItem armorPiece(ArmorSet set, ArmorType type) {
        return ARMOR.get(set).get(type).get();
    }

    public static ArtifactItem artifact(Artifact artifact) {
        return ARTIFACTS.get(artifact).get();
    }

    public static PrimordialItem primordial(PrimordialElement element) {
        return PRIMORDIALS.get(element).get();
    }

    /** Registers the item that places a block. Called by {@link com.relicbound.block.ModBlocks}. */
    public static void registerBlockItem(String name, Supplier<? extends Block> block) {
        register(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    private static RegistryObject<SpawnEggItem> spawnEgg(String mob, Supplier<? extends EntityType<?>> type) {
        return register(mob + "_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(type.get())));
    }

    private static <I extends Item> RegistryObject<I> register(String name, Function<Item.Properties, I> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(ITEMS.key(name))));
    }
}
