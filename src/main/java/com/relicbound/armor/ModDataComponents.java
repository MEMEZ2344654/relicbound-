package com.relicbound.armor;

import com.relicbound.Relicbound;
import com.relicbound.artifact.ArtifactState;
import com.relicbound.primordial.PrimordialBond;
import com.relicbound.rarity.RolledGear;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Extra data stored on item stacks. It is saved with the item and sent to clients. */
public final class ModDataComponents {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Relicbound.MOD_ID);

    public static final RegistryObject<DataComponentType<ArmorDesign>> ARMOR_DESIGN = COMPONENTS.register("armor_design",
        () -> DataComponentType.<ArmorDesign>builder()
            .persistent(ArmorDesign.CODEC)
            .networkSynchronized(ArmorDesign.STREAM_CODEC)
            .build());

    public static final RegistryObject<DataComponentType<Integer>> ARMOR_LEVEL = COMPONENTS.register("armor_level",
        () -> DataComponentType.<Integer>builder()
            .persistent(ExtraCodecs.NON_NEGATIVE_INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .build());

    public static final RegistryObject<DataComponentType<RolledGear>> ROLLED_GEAR = COMPONENTS.register("rolled_gear",
        () -> DataComponentType.<RolledGear>builder()
            .persistent(RolledGear.CODEC)
            .networkSynchronized(RolledGear.STREAM_CODEC)
            .build());

    public static final RegistryObject<DataComponentType<ArtifactState>> ARTIFACT = COMPONENTS.register("artifact",
        () -> DataComponentType.<ArtifactState>builder()
            .persistent(ArtifactState.CODEC)
            .networkSynchronized(ArtifactState.STREAM_CODEC)
            .build());

    public static final RegistryObject<DataComponentType<PrimordialBond>> PRIMORDIAL_BOND = COMPONENTS.register("primordial_bond",
        () -> DataComponentType.<PrimordialBond>builder()
            .persistent(PrimordialBond.CODEC)
            .networkSynchronized(PrimordialBond.STREAM_CODEC)
            .build());

    private ModDataComponents() {
    }

    public static void register(BusGroup modBusGroup) {
        COMPONENTS.register(modBusGroup);
    }
}
