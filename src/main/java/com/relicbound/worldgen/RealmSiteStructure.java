package com.relicbound.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.realm.Realm;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Arrays;
import java.util.Optional;

/** The arenas of the realms' rulers, and the ruins of those who came before. */
public final class RealmSiteStructure extends Structure {
    private static final Codec<Realm> REALM_CODEC = StringRepresentable.fromEnum(Realm::values);

    public static final MapCodec<RealmSiteStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        settingsCodec(instance),
        REALM_CODEC.fieldOf("realm").forGetter(structure -> structure.realm),
        Codec.BOOL.fieldOf("arena").forGetter(structure -> structure.arena)
    ).apply(instance, RealmSiteStructure::new));

    /** Lower ground than this is the bottom of a chasm, or no ground at all. */
    private static final int MIN_HEIGHT = 40;

    private final Realm realm;
    private final boolean arena;

    public RealmSiteStructure(StructureSettings settings, Realm realm, boolean arena) {
        super(settings);
        this.realm = realm;
        this.arena = arena;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        int radius = this.arena ? RealmSitePiece.ARENA_RADIUS : RealmSitePiece.RUIN_RADIUS;
        int[] heights = new int[9];
        for (int probe = 0; probe < heights.length; probe++) {
            heights[probe] = context.chunkGenerator().getFirstOccupiedHeight(x + (probe % 3 - 1) * radius, z + (probe / 3 - 1) * radius,
                Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        }
        int[] ground = Arrays.stream(heights).filter(height -> height >= Math.max(MIN_HEIGHT, context.chunkGenerator().getSeaLevel())).sorted().toArray();
        // An arena may hang over an edge, as long as there is a way to walk onto it. A ruin may not.
        if (ground.length < (this.arena ? 4 : 9) || !this.arena && ground[8] - ground[0] > 4) {
            return Optional.empty();
        }
        BlockPos middle = new BlockPos(x, ground[ground.length / 2], z);
        return Optional.of(new GenerationStub(middle, builder -> builder.addPiece(new RealmSitePiece(middle, this.realm, this.arena))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.REALM_SITE.get();
    }
}
