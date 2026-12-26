package com.relicbound.item;

import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorSet;
import com.relicbound.armor.ArmorSets;
import com.relicbound.dungeon.DungeonDifficulty;
import com.relicbound.entity.ModEntities;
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
