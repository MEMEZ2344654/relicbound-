package com.relicbound.loot;

import com.relicbound.Relicbound;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Loot functions that loot tables, ours and those of data packs, can use. */
public final class ModLootFunctions {
    private static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, Relicbound.MOD_ID);

    public static final RegistryObject<LootItemFunctionType<RollGearFunction>> ROLL_GEAR =
        FUNCTIONS.register("roll_gear", () -> new LootItemFunctionType<>(RollGearFunction.CODEC));

    private ModLootFunctions() {
    }

    public static void register(BusGroup modBusGroup) {
        FUNCTIONS.register(modBusGroup);
    }
}
