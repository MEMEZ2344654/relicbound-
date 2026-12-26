package com.relicbound.worldgen;

import com.relicbound.Relicbound;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Kinds of structures. Where they appear is set in data files under {@code worldgen}. */
public final class ModStructures {
    private static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, Relicbound.MOD_ID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, Relicbound.MOD_ID);

    public static final RegistryObject<StructureType<CursedShrineStructure>> CURSED_SHRINE =
        TYPES.register("cursed_shrine", () -> () -> CursedShrineStructure.CODEC);
    public static final RegistryObject<StructurePieceType> CURSED_SHRINE_PIECE =
        PIECES.register("cursed_shrine", () -> (StructurePieceType.ContextlessType) CursedShrinePiece::new);

    /** Shrines that the Whispering Compass finds. */
    public static final TagKey<Structure> SHRINES =
        TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "cursed_shrines"));

    private ModStructures() {
    }

    public static void register(BusGroup modBusGroup) {
        TYPES.register(modBusGroup);
        PIECES.register(modBusGroup);
    }
}
