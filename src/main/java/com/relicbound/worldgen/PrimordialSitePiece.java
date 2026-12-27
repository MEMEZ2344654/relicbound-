package com.relicbound.worldgen;

import com.mojang.serialization.Codec;
import com.relicbound.block.ElementalAltarBlock;
import com.relicbound.block.ModBlocks;
import com.relicbound.block.ResonantStoneBlock;
import com.relicbound.primordial.PrimordialElement;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Builds one of the hidden places. Chunks are built one at a time, so everything random depends on the position alone. */
public final class PrimordialSitePiece extends StructurePiece {
    enum Kind implements StringRepresentable {
        VAULT(11, 1, 10),
        STONE_CIRCLE(7, 4, 5),
        DROWNED_SHRINE(10, 6, 10),
        SKY_SHRINE(10, 5, 9);

        static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final int radius;
        private final int down;
        private final int up;

        Kind(int radius, int down, int up) {
            this.radius = radius;
            this.down = down;
            this.up = up;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    private static final int STONE_DISTANCE = 6;

    private final BlockPos middle;
    private final Kind kind;

    PrimordialSitePiece(BlockPos middle, Kind kind) {
        super(ModStructures.PRIMORDIAL_SITE_PIECE.get(), 0, new BoundingBox(middle.getX() - kind.radius, middle.getY() - kind.down, middle.getZ() - kind.radius,
            middle.getX() + kind.radius, middle.getY() + kind.up, middle.getZ() + kind.radius));
        this.middle = middle;
        this.kind = kind;
    }

    PrimordialSitePiece(CompoundTag tag) {
        super(ModStructures.PRIMORDIAL_SITE_PIECE.get(), tag);
        this.middle = tag.read("middle", BlockPos.CODEC).orElse(this.boundingBox.getCenter());
        this.kind = tag.read("kind", Kind.CODEC).orElse(Kind.STONE_CIRCLE);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.store("middle", BlockPos.CODEC, this.middle);
        tag.store("kind", Kind.CODEC, this.kind);
    }

    private record Site(WorldGenLevel level, BoundingBox chunk) {
        void set(BlockPos pos, BlockState state) {
            if (this.chunk.isInside(pos)) {
                this.level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    private RandomSource randomAt(int x, int y, int z) {
        return RandomSource.create(HashCommon.mix(this.middle.offset(x, y, z).asLong()));
    }

    private static BlockState pick(RandomSource random, List<Block> blocks) {
        return blocks.get(random.nextInt(blocks.size())).defaultBlockState();
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos chunkPos, BlockPos pivot) {
        Site site = new Site(level, chunk);
        switch (this.kind) {
            case VAULT -> this.buildVault(site);
            case STONE_CIRCLE -> this.buildCircle(site);
            case DROWNED_SHRINE -> this.buildDrownedShrine(site);
            case SKY_SHRINE -> this.buildSkyShrine(site);
        }
    }

    private void altar(Site site, BlockPos pos, PrimordialElement element, boolean water) {
        site.set(pos, ModBlocks.ELEMENTAL_ALTAR.get().defaultBlockState().setValue(ElementalAltarBlock.ELEMENT, element).setValue(ElementalAltarBlock.WATERLOGGED, water));
    }

    // --- Earth -----------------------------------------------------------------------------------------------------

    private static final List<Block> VAULT_WALL = List.of(Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES, Blocks.MOSS_BLOCK);
    private static final List<Block> VAULT_FLOOR = List.of(Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_TILES, Blocks.MOSS_BLOCK);

    /** A round hall without any door. */
    private void buildVault(Site site) {
        int radius = this.kind.radius;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance > radius + 0.3) {
                    continue;
                }
                // The ceiling is a dome.
                int ceiling = 4 + (int) Math.round(Math.sqrt(Math.max(0.0, 1.0 - distance * distance / (radius * radius))) * 5.0);
                for (int y = -1; y <= ceiling; y++) {
                    RandomSource random = this.randomAt(x, y, z);
                    boolean wall = distance > radius - 1.2 || y == ceiling;
                    site.set(this.middle.offset(x, y, z), y <= 0 ? pick(random, VAULT_FLOOR) : wall ? pick(random, VAULT_WALL) : Blocks.CAVE_AIR.defaultBlockState());
                }
                if (distance > 7.5 && distance < 8.5 && (Math.abs(x) + Math.abs(z)) % 5 == 0) {
                    site.set(this.middle.offset(x, ceiling, z), Blocks.VERDANT_FROGLIGHT.defaultBlockState());
                }
            }
        }
        for (int corner = 0; corner < 4; corner++) {
            int x = corner < 2 ? 6 : -6;
            int z = corner % 2 == 0 ? 6 : -6;
            for (int y = 1; y <= 7; y++) {
                site.set(this.middle.offset(x, y, z), y == 3 ? Blocks.VERDANT_FROGLIGHT.defaultBlockState() : Blocks.CHISELED_DEEPSLATE.defaultBlockState());
            }
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            site.set(this.middle.above().relative(side), Blocks.MOSS_CARPET.defaultBlockState());
        }
        BlockState stone = ModBlocks.RESONANT_STONE.get().defaultBlockState();
        site.set(this.middle.above().north(STONE_DISTANCE), stone.setValue(ResonantStoneBlock.NOTE, 0));
        site.set(this.middle.above().east(STONE_DISTANCE), stone.setValue(ResonantStoneBlock.NOTE, 1));
        site.set(this.middle.above().south(STONE_DISTANCE), stone.setValue(ResonantStoneBlock.NOTE, 2));
        site.set(this.middle.above().west(STONE_DISTANCE), stone.setValue(ResonantStoneBlock.NOTE, 3));
        this.altar(site, this.middle.above(), PrimordialElement.EARTH, false);
    }

    /** All that can be seen from above: seven stones, and an eighth in the middle that points down. */
    private void buildCircle(Site site) {
        for (int stone = 0; stone < 7; stone++) {
            double angle = Math.PI * 2.0 * stone / 7.0;
            int x = (int) Math.round(Math.cos(angle) * 5.0);
            int z = (int) Math.round(Math.sin(angle) * 5.0);
            RandomSource random = this.randomAt(x, 0, z);
            int height = 1 + random.nextInt(3);
            for (int y = -3; y <= height; y++) {
                site.set(this.middle.offset(x, y, z), random.nextInt(3) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            }
        }
        site.set(this.middle, Blocks.CHISELED_DEEPSLATE.defaultBlockState());
        site.set(this.middle.above(), Blocks.MOSS_CARPET.defaultBlockState());
    }

    // --- Water -----------------------------------------------------------------------------------------------------

    private static final List<Block> DROWNED_FLOOR = List.of(Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE, Blocks.DARK_PRISMARINE);

    private void buildDrownedShrine(Site site) {
        BlockState water = Blocks.WATER.defaultBlockState();
        int radius = this.kind.radius;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                RandomSource random = this.randomAt(x, 0, z);
                if (distance > radius - random.nextFloat() * 1.5) {
                    continue;
                }
                for (int y = -5; y <= 0; y++) {
                    site.set(this.middle.offset(x, y, z), pick(random, DROWNED_FLOOR));
                }
                for (int y = 1; y <= 9; y++) {
                    site.set(this.middle.offset(x, y, z), water);
                }
                if (distance < 3.3) {
                    site.set(this.middle.offset(x, 1, z), distance < 1.1 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState());
                }
            }
        }
        for (int pillar = 0; pillar < 8; pillar++) {
            double angle = Math.PI * 2.0 * pillar / 8.0;
            int x = (int) Math.round(Math.cos(angle) * 7.0);
            int z = (int) Math.round(Math.sin(angle) * 7.0);
            int height = 3 + this.randomAt(x, 1, z).nextInt(6);
            for (int y = 1; y <= height; y++) {
                site.set(this.middle.offset(x, y, z), y == height ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState());
            }
        }
        this.altar(site, this.middle.above(2), PrimordialElement.WATER, true);
    }

    // --- Wind ------------------------------------------------------------------------------------------------------

    private void buildSkyShrine(Site site) {
        BlockState bricks = ModBlocks.SKYSTONE_BRICKS.get().defaultBlockState();
        BlockState cloud = ModBlocks.CLOUD.get().defaultBlockState();
        int radius = this.kind.radius;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                RandomSource random = this.randomAt(x, 0, z);
                if (distance < 4.4) {
                    site.set(this.middle.offset(x, 0, z), distance < 1.5 ? Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState() : bricks);
                    int depth = (int) ((4.4 - distance) * 0.9 + random.nextFloat());
                    for (int y = 1; y <= depth; y++) {
                        site.set(this.middle.offset(x, -y, z), ModBlocks.SKYSTONE.get().defaultBlockState());
                    }
                } else if (distance > 7.6 && distance < 9.4 && random.nextInt(4) != 0) {
                    // A broken ring of cloud and stone around it.
                    site.set(this.middle.offset(x, random.nextInt(2) - 1, z), random.nextInt(3) == 0 ? bricks : cloud);
                }
            }
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos foot = this.middle.relative(side, 8);
            for (int y = 0; y <= 6; y++) {
                site.set(foot.above(y), y == 6 ? Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState() : bricks);
            }
        }
        this.altar(site, this.middle.above(), PrimordialElement.WIND, false);
    }
}
