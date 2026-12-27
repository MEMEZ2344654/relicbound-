package com.relicbound.loot;

import com.mojang.serialization.MapCodec;
import com.relicbound.Relicbound;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** The kinds of loot changes the mod can make. The changes themselves are data files under {@code loot_modifiers}. */
public final class ModLootModifiers {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS =
        DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Relicbound.MOD_ID);

    static {
        MODIFIERS.register("gear_drop", () -> GearDropModifier.CODEC);
        MODIFIERS.register("key_drop", () -> KeyDropModifier.CODEC);
        MODIFIERS.register("artifact_drop", () -> ArtifactDropModifier.CODEC);
        MODIFIERS.register("roll_rarity", () -> RollRarityModifier.CODEC);
    }

    private ModLootModifiers() {
    }

    public static void register(BusGroup modBusGroup) {
        MODIFIERS.register(modBusGroup);
    }
}
