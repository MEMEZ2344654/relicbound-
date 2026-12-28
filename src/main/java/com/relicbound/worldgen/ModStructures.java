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

    public static final RegistryObject<StructureType<RealmSiteStructure>> REALM_SITE =
        TYPES.register("realm_site", () -> () -> RealmSiteStructure.CODEC);
    public static final RegistryObject<StructurePieceType> REALM_SITE_PIECE =
        PIECES.register("realm_site", () -> (StructurePieceType.ContextlessType) RealmSitePiece::new);

    public static final RegistryObject<StructureType<PrimordialSiteStructure>> PRIMORDIAL_SITE =
        TYPES.register("primordial_site", () -> () -> PrimordialSiteStructure.CODEC);
    public static final RegistryObject<StructurePieceType> PRIMORDIAL_SITE_PIECE =
        PIECES.register("primordial_site", () -> (StructurePieceType.ContextlessType) PrimordialSitePiece::new);

    /** Shrines that the Whispering Compass finds. */
    public static final TagKey<Structure> SHRINES =
        TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "cursed_shrines"));

    /** Arenas that it finds in the realms. */
    public static final TagKey<Structure> REALM_ARENAS =
        TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "realm_arenas"));

    private ModStructures() {
    }

    public static void register(BusGroup modBusGroup) {
        TYPES.register(modBusGroup);
        PIECES.register(modBusGroup);
    }
}
