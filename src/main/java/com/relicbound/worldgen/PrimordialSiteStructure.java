package com.relicbound.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.primordial.PrimordialElement;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** The hidden places of Earth, Water and Wind: a sealed vault deep below, a shrine on the bottom of the sea, and one high above Skyreach. */
public final class PrimordialSiteStructure extends Structure {
    public static final MapCodec<PrimordialSiteStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        settingsCodec(instance),
        PrimordialElement.CODEC.fieldOf("element").forGetter(structure -> structure.element)
    ).apply(instance, PrimordialSiteStructure::new));

    private static final int VAULT_ABOVE_BOTTOM = 18;
    private static final int MIN_WATER = 22;
    private static final int ABOVE_ISLANDS = 70;
    private static final int BELOW_SKY = 40;

    private final PrimordialElement element;

    public PrimordialSiteStructure(StructureSettings settings, PrimordialElement element) {
        super(settings);
        this.element = element;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        Heightmap.Types ground = this.element == PrimordialElement.WATER ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
        int height = context.chunkGenerator().getFirstOccupiedHeight(x, z, ground, context.heightAccessor(), context.randomState());
        int seaLevel = context.chunkGenerator().getSeaLevel();
        int bottom = context.heightAccessor().getMinY();
        int top = context.heightAccessor().getMaxY();
        return switch (this.element) {
            case EARTH -> {
                if (height < seaLevel) {
                    yield Optional.empty();
                }
                BlockPos vault = new BlockPos(x, bottom + VAULT_ABOVE_BOTTOM, z);
                yield Optional.of(new GenerationStub(vault.atY(height), builder -> {
                    builder.addPiece(new PrimordialSitePiece(vault, PrimordialSitePiece.Kind.VAULT));
                    builder.addPiece(new PrimordialSitePiece(vault.atY(height), PrimordialSitePiece.Kind.STONE_CIRCLE));
                }));
            }
            case WATER -> {
                if (height > seaLevel - MIN_WATER) {
                    yield Optional.empty();
                }
                BlockPos shrine = new BlockPos(x, height, z);
                yield Optional.of(new GenerationStub(shrine, builder -> builder.addPiece(new PrimordialSitePiece(shrine, PrimordialSitePiece.Kind.DROWNED_SHRINE))));
            }
            case WIND -> {
                BlockPos shrine = new BlockPos(x, Math.min(top - BELOW_SKY, Math.max(height, seaLevel) + ABOVE_ISLANDS), z);
                yield Optional.of(new GenerationStub(shrine, builder -> builder.addPiece(new PrimordialSitePiece(shrine, PrimordialSitePiece.Kind.SKY_SHRINE))));
            }
            // The others have no place of their own.
            default -> Optional.empty();
        };
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.PRIMORDIAL_SITE.get();
    }
}
