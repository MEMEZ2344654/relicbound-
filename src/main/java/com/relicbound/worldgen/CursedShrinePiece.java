package com.relicbound.worldgen;

import com.relicbound.Relicbound;
import com.relicbound.block.CursedMonolithBlock;
import com.relicbound.block.ModBlocks;
import com.relicbound.boss.CursedBossKind;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;

/**
 * Builds a shrine: a round floor with broken pillars, the monolith in the middle, and a hidden chamber below with an altar
 * and two chests. Chunks are built one at a time, so everything random depends on the position alone.
 */
public final class CursedShrinePiece extends StructurePiece {
    public static final int RADIUS = 11;

    private static final int CHAMBER_RADIUS = 4;
    private static final int CHAMBER_FLOOR = -6;
    private static final int CHAMBER_HEIGHT = 4;
    private static final int PILLARS = 8;
    private static final double PILLAR_DISTANCE = 8.0;
    /** The ladder down, seen from the monolith. */
    private static final int LADDER_X = 3;
    private static final int LADDER_Z = 3;

    /** @param floor mixed at random */
    private record Theme(List<BlockState> floor, BlockState wall, BlockState pillar, BlockState glow, BlockState growth, BlockState lantern) {
        static Theme of(CursedBossKind kind) {
            return switch (kind) {
                case TYRANT -> new Theme(
                    List.of(Blocks.RED_NETHER_BRICKS.defaultBlockState(), Blocks.RED_NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(),
                        Blocks.CRACKED_NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_WART_BLOCK.defaultBlockState()),
                    Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.CRIMSON_HYPHAE.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState(),
                    Blocks.NETHER_WART_BLOCK.defaultBlockState(), Blocks.LANTERN.defaultBlockState());
                // Rulers of realms have arenas instead, so this is always the Watcher.
                default -> new Theme(
                    List.of(Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState(),
                        Blocks.DARK_PRISMARINE.defaultBlockState(), Blocks.SCULK.defaultBlockState()),
                    Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState(),
                    Blocks.SCULK.defaultBlockState(), Blocks.SOUL_LANTERN.defaultBlockState());
            };
        }
    }

    private final BlockPos middle;
    private final CursedBossKind kind;

    /** @param middle the ground in the middle of the shrine */
    CursedShrinePiece(BlockPos middle, CursedBossKind kind) {
        super(ModStructures.CURSED_SHRINE_PIECE.get(), 0, new BoundingBox(middle.getX() - RADIUS, middle.getY() + CHAMBER_FLOOR - 1, middle.getZ() - RADIUS,
            middle.getX() + RADIUS, middle.getY() + 10, middle.getZ() + RADIUS));
        this.middle = middle;
        this.kind = kind;
    }

    CursedShrinePiece(CompoundTag tag) {
        super(ModStructures.CURSED_SHRINE_PIECE.get(), tag);
        this.middle = tag.read("middle", BlockPos.CODEC).orElse(this.boundingBox.getCenter());
        this.kind = tag.read("kind", CursedBossKind.CODEC).orElse(CursedBossKind.TYRANT);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.store("middle", BlockPos.CODEC, this.middle);
        tag.store("kind", CursedBossKind.CODEC, this.kind);
    }

    /** One chunk of the shrine. */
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

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos chunkPos, BlockPos pivot) {
        Site site = new Site(level, chunk);
        Theme theme = Theme.of(this.kind);
        this.buildFloor(site, theme);
        this.buildChamber(site, theme);
        this.buildPillars(site, theme);
        BlockState monolith = ModBlocks.CURSED_MONOLITH.get().defaultBlockState().setValue(CursedMonolithBlock.KIND, this.kind);
        site.set(this.middle.above(2), monolith);
        site.set(this.middle.above(3), Blocks.AIR.defaultBlockState());
        this.placeChest(site, random, new BlockPos(-3, CHAMBER_FLOOR + 1, 0), Direction.EAST);
        this.placeChest(site, random, new BlockPos(0, CHAMBER_FLOOR + 1, -3), Direction.SOUTH);
    }

    private void buildFloor(Site site, Theme theme) {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                double distance = Math.sqrt(x * x + z * z);
                RandomSource random = this.randomAt(x, 0, z);
                // The edge crumbles away.
                if (distance > RADIUS - random.nextFloat() * 2.5) {
                    continue;
                }
                for (int up = 1; up <= 10; up++) {
                    site.set(this.middle.offset(x, up, z), Blocks.AIR.defaultBlockState());
                }
                site.set(this.middle.offset(x, 0, z), theme.floor.get(random.nextInt(theme.floor.size())));
                this.buildFoundation(site, theme, this.middle.offset(x, -1, z));
                if (distance < 2.6) {
                    site.set(this.middle.offset(x, 1, z), distance < 1.0 ? theme.glow : theme.wall);
                } else if (distance > 5.0 && random.nextInt(14) == 0) {
                    site.set(this.middle.offset(x, 1, z), theme.growth);
                }
            }
        }
    }

    /** Fills gaps below the floor, down to the first solid ground. */
    private void buildFoundation(Site site, Theme theme, BlockPos top) {
        if (!site.chunk.isInside(top)) {
            return;
        }
        BlockPos.MutableBlockPos pos = top.mutable();
        for (int depth = 0; depth < 12; depth++) {
            BlockState state = site.level.getBlockState(pos);
            if (depth > 1 && !state.isAir() && state.getFluidState().isEmpty() && !state.canBeReplaced()) {
                return;
            }
            site.level.setBlock(pos, theme.wall, Block.UPDATE_CLIENTS);
            pos.move(Direction.DOWN);
        }
    }

    private void buildPillars(Site site, Theme theme) {
        for (int pillar = 0; pillar < PILLARS; pillar++) {
            double angle = Math.PI * 2.0 * pillar / PILLARS + 0.3;
            int x = (int) Math.round(Math.cos(angle) * PILLAR_DISTANCE);
            int z = (int) Math.round(Math.sin(angle) * PILLAR_DISTANCE);
            RandomSource random = this.randomAt(x, 1, z);
            int height = 2 + random.nextInt(6);
            for (int up = 1; up <= height; up++) {
                site.set(this.middle.offset(x, up, z), up == 3 ? theme.glow : theme.pillar);
            }
            for (Direction side : Direction.Plane.HORIZONTAL) {
                site.set(this.middle.offset(x, 1, z).relative(side), theme.wall);
            }
            // Only whole pillars still carry a light. The others lie around in pieces.
            if (height >= 5) {
                site.set(this.middle.offset(x, height + 1, z), theme.lantern.setValue(LanternBlock.HANGING, false));
            } else {
                Direction fallen = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                site.set(this.middle.offset(x, 1, z).relative(fallen, 2), theme.pillar);
            }
        }
    }

    private void buildChamber(Site site, Theme theme) {
        int wall = CHAMBER_RADIUS + 1;
        for (int x = -wall; x <= wall; x++) {
            for (int z = -wall; z <= wall; z++) {
                for (int up = 0; up <= CHAMBER_HEIGHT + 1; up++) {
                    boolean solid = Math.abs(x) == wall || Math.abs(z) == wall || up == 0 || up == CHAMBER_HEIGHT + 1;
                    site.set(this.middle.offset(x, CHAMBER_FLOOR + up, z), solid ? theme.wall : Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int x = -CHAMBER_RADIUS; x <= CHAMBER_RADIUS; x += 2 * CHAMBER_RADIUS) {
            for (int z = -CHAMBER_RADIUS; z <= CHAMBER_RADIUS; z += 2 * CHAMBER_RADIUS) {
                for (int up = 1; up <= CHAMBER_HEIGHT; up++) {
                    site.set(this.middle.offset(x, CHAMBER_FLOOR + up, z), up == 2 ? theme.glow : theme.pillar);
                }
            }
        }
        site.set(this.middle.offset(0, CHAMBER_FLOOR + 1, 0), ModBlocks.CURSED_ALTAR.get().defaultBlockState());
        site.set(this.middle.offset(0, CHAMBER_FLOOR + CHAMBER_HEIGHT, 0), theme.lantern.setValue(LanternBlock.HANGING, true));
        // The shaft up to the surface. The ladder hangs on a column of its own.
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST);
        for (int y = CHAMBER_FLOOR + 1; y <= 0; y++) {
            site.set(this.middle.offset(LADDER_X + 1, y, LADDER_Z), theme.wall);
            site.set(this.middle.offset(LADDER_X, y, LADDER_Z), ladder);
        }
        site.set(this.middle.offset(LADDER_X, 1, LADDER_Z), Blocks.AIR.defaultBlockState());
    }

    private void placeChest(Site site, RandomSource random, BlockPos offset, Direction facing) {
        BlockPos pos = this.middle.offset(offset);
        if (site.chunk.isInside(pos)) {
            site.set(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
            ResourceKey<LootTable> loot = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "cursed/shrine_chest"));
            RandomizableContainer.setBlockEntityLootTable(site.level, random, pos, loot);
        }
    }
}
