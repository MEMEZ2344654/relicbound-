package com.relicbound.item;

import com.relicbound.Relicbound;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collection;
import java.util.function.Function;
import java.util.function.Supplier;

/** Every item added by the mod, including the items that place blocks. */
public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Relicbound.MOD_ID);

    public static final RegistryObject<Item> RUNESTEEL_BLEND = register("runesteel_blend", Item::new);
    public static final RegistryObject<Item> RUNESTEEL_INGOT = register("runesteel_ingot", Item::new);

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

    /** Registers the item that places a block. Called by {@link com.relicbound.block.ModBlocks}. */
    public static void registerBlockItem(String name, Supplier<? extends Block> block) {
        register(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    private static <I extends Item> RegistryObject<I> register(String name, Function<Item.Properties, I> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(ITEMS.key(name))));
    }
}
