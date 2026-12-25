package com.relicbound.item;

import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorPieceItem;
import com.relicbound.armor.ArmorSet;
import com.relicbound.armor.ArmorSets;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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

    private static <I extends Item> RegistryObject<I> register(String name, Function<Item.Properties, I> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(ITEMS.key(name))));
    }
}
