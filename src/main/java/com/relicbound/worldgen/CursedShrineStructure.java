package com.relicbound.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.boss.CursedBossKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/** A ruined shrine with a monolith in its middle. The structure files decide which boss sleeps in it, and in which biomes. */
public final class CursedShrineStructure extends Structure {
    public static final MapCodec<CursedShrineStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        settingsCodec(instance),
        CursedBossKind.CODEC.fieldOf("kind").forGetter(structure -> structure.kind)
    ).apply(instance, CursedShrineStructure::new));

    /** Shrines need fairly even ground. */
    private static final int MAX_SLOPE = 5;

    private final CursedBossKind kind;

    public CursedShrineStructure(StructureSettings settings, CursedBossKind kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        // Looking up heights is slow, and compasses check many places at once. Oceans and the like can be ruled out quickly.
        Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(context.chunkGenerator().getSeaLevel()),
            QuartPos.fromBlock(z), context.randomState().sampler());
        if (!context.validBiome().test(biome)) {
            return Optional.empty();
        }
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                int height = context.chunkGenerator().getFirstOccupiedHeight(x + offsetX * CursedShrinePiece.RADIUS, z + offsetZ * CursedShrinePiece.RADIUS,
                    Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
                lowest = Math.min(lowest, height);
                highest = Math.max(highest, height);
                if (highest - lowest > MAX_SLOPE || lowest < context.chunkGenerator().getSeaLevel()) {
                    return Optional.empty();
                }
            }
        }
        BlockPos middle = new BlockPos(x, (lowest + highest) / 2, z);
        return Optional.of(new GenerationStub(middle, builder -> builder.addPiece(new CursedShrinePiece(middle, this.kind))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.CURSED_SHRINE.get();
    }
}
