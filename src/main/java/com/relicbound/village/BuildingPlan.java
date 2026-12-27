package com.relicbound.village;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The blocks of a building in the order they are placed, from the bottom up. Height 0 is the ground itself. Plans only
 * depend on type and materials, so an unfinished building goes on where it stopped after a restart. Do not change the order
 * of existing plans.
 */
public final class BuildingPlan {
    public record Part(BlockPos offset, BlockState state) {
    }

    private record Key(BuildingType type, Palette palette) {
    }

    private static final Map<Key, BuildingPlan> PLANS = new ConcurrentHashMap<>();

    private final Palette palette;
    private final Map<BlockPos, BlockState> blocks = new HashMap<>();
    private final List<Part> parts;
    /** Where the owner stands during the day, and at night. */
    private BlockPos workplace = new BlockPos(0, 1, 0);

    private BuildingPlan(BuildingType type, Palette palette) {
        this.palette = palette;
        this.clear(type);
        switch (type) {
            case STALL -> this.stall();
            case SMITHY -> this.smithy();
            case COTTAGE -> this.cottage();
            case WATCHTOWER -> this.watchtower();
            case ARCHIVE -> this.archive();
            case BARRACKS -> this.barracks();
            case MONUMENT -> this.monument();
        }
        List<Part> ordered = new ArrayList<>();
        this.blocks.forEach((offset, state) -> ordered.add(new Part(offset, state)));
        ordered.sort(Comparator.<Part>comparingInt(part -> part.offset.getY()).thenComparingInt(part -> part.offset.getZ()).thenComparingInt(part -> part.offset.getX()));
        this.parts = List.copyOf(ordered);
    }

    public static BuildingPlan of(BuildingType type, Palette palette) {
        return PLANS.computeIfAbsent(new Key(type, palette), key -> new BuildingPlan(key.type, key.palette));
    }

    public List<Part> parts() {
        return this.parts;
    }

    public BlockPos workplace() {
        return this.workplace;
    }

    // --- Tools -----------------------------------------------------------------------------------------------------

    private void set(int x, int y, int z, BlockState state) {
        this.blocks.put(new BlockPos(x, y, z), state);
    }

    private void set(int x, int y, int z, Block block) {
        this.set(x, y, z, block.defaultBlockState());
    }

    private void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    this.set(x, y, z, block);
                }
            }
        }
    }

    /** Takes away grass, and bumps in the ground. */
    private void clear(BuildingType type) {
        int height = type == BuildingType.WATCHTOWER ? 3 : 4;
        this.fill(-type.halfX(), 1, -type.halfZ(), type.halfX(), height, type.halfZ(), Blocks.AIR);
    }

    private static BlockState stairs(Block block, Direction ascending) {
        return block.defaultBlockState().setValue(StairBlock.FACING, ascending);
    }

    private static BlockState facing(Block block, Direction direction) {
        return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction);
    }

    private void walls(int halfX, int halfZ, int fromY, int toY, Block block) {
        for (int y = fromY; y <= toY; y++) {
            for (int x = -halfX; x <= halfX; x++) {
                this.set(x, y, -halfZ, block);
                this.set(x, y, halfZ, block);
            }
            for (int z = -halfZ; z <= halfZ; z++) {
                this.set(-halfX, y, z, block);
                this.set(halfX, y, z, block);
            }
        }
    }

    private void corners(int halfX, int halfZ, int fromY, int toY, Block block) {
        for (int y = fromY; y <= toY; y++) {
            for (int x : new int[] {-halfX, halfX}) {
                for (int z : new int[] {-halfZ, halfZ}) {
                    this.set(x, y, z, block);
                }
            }
        }
    }

    /** A pitched roof with its ridge along X. It reaches one block over the walls on every side. */
    private void roof(int halfX, int halfZ, int y, Block gable) {
        for (int step = 0; step <= halfZ + 1; step++) {
            int z = halfZ + 1 - step;
            for (int x = -halfX - 1; x <= halfX + 1; x++) {
                if (z == 0) {
                    this.set(x, y + step, 0, this.palette.slab.defaultBlockState());
                } else {
                    this.set(x, y + step, z, stairs(this.palette.stairs, Direction.NORTH));
                    this.set(x, y + step, -z, stairs(this.palette.stairs, Direction.SOUTH));
                }
            }
            // Closes the triangle at both ends.
            for (int inner = -z + 1; inner < z; inner++) {
                if (Math.abs(inner) <= halfZ) {
                    this.set(-halfX, y + step, inner, gable);
                    this.set(halfX, y + step, inner, gable);
                }
            }
        }
    }

    private void door(int x, int z, Direction inward) {
        BlockState door = this.palette.door.defaultBlockState().setValue(DoorBlock.FACING, inward);
        this.set(x, 1, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        this.set(x, 2, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private void bed(int x, int z, Direction toHead, Block bed) {
        BlockState state = facing(bed, toHead);
        this.set(x, 1, z, state.setValue(BedBlock.PART, BedPart.FOOT));
        this.set(x + toHead.getStepX(), 1, z + toHead.getStepZ(), state.setValue(BedBlock.PART, BedPart.HEAD));
    }

    private void lantern(int x, int y, int z, boolean hanging) {
        this.set(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging));
    }

    // --- Buildings -------------------------------------------------------------------------------------------------

    private void stall() {
        this.fill(-2, 0, -1, 2, 0, 1, this.palette.planks);
        for (int y = 1; y <= 2; y++) {
            this.corners(2, 1, y, y, this.palette.fence);
        }
        for (int x = -2; x <= 2; x++) {
            Block cloth = x % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL;
            for (int z = -1; z <= 2; z++) {
                this.set(x, 3, z, cloth);
            }
        }
        for (int x = -1; x <= 1; x++) {
            this.set(x, 1, 1, this.palette.slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        }
        this.set(-1, 1, -1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        this.set(1, 1, -1, Blocks.HAY_BLOCK);
        this.set(1, 2, -1, Blocks.PUMPKIN);
        this.lantern(0, 2, -1, true);
        this.workplace = new BlockPos(0, 1, 0);
    }

    private void smithy() {
        this.fill(-3, 0, -2, 3, 0, 2, this.palette.foundation);
        this.walls(3, 2, 1, 3, this.palette.planks);
        this.walls(3, 2, 1, 1, this.palette.foundation);
        this.corners(3, 2, 1, 3, this.palette.log);
        // The front is open, so that everyone can watch.
        this.fill(-1, 1, 2, 2, 2, 2, Blocks.AIR);
        this.set(-2, 2, 2, Blocks.GLASS_PANE);
        this.set(-3, 2, 0, Blocks.GLASS_PANE);
        this.set(3, 2, 0, Blocks.GLASS_PANE);
        this.roof(3, 2, 4, this.palette.planks);
        this.set(-2, 1, -1, facing(Blocks.BLAST_FURNACE, Direction.SOUTH));
        this.set(-1, 1, -1, facing(Blocks.FURNACE, Direction.SOUTH));
        this.set(-2, 2, -1, this.palette.bricks);
        this.set(-2, 3, -1, this.palette.bricks);
        this.set(0, 1, -1, Blocks.SMITHING_TABLE);
        this.set(1, 1, -1, Blocks.CAULDRON);
        this.set(2, 1, -1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        this.set(0, 1, 1, facing(Blocks.DAMAGED_ANVIL, Direction.WEST));
        this.lantern(1, 3, 1, true);
        this.set(1, 4, 1, this.palette.planks);
        this.workplace = new BlockPos(1, 1, 0);
    }

    private void cottage() {
        this.fill(-3, 0, -2, 3, 0, 2, this.palette.planks);
        this.walls(3, 2, 1, 3, this.palette.planks);
        this.walls(3, 2, 1, 1, this.palette.foundation);
        this.corners(3, 2, 1, 3, this.palette.log);
        this.door(0, 2, Direction.NORTH);
        this.set(-2, 2, 2, Blocks.GLASS_PANE);
        this.set(2, 2, 2, Blocks.GLASS_PANE);
        this.set(-2, 2, -2, Blocks.GLASS_PANE);
        this.set(2, 2, -2, Blocks.GLASS_PANE);
        this.set(-3, 2, 0, Blocks.GLASS_PANE);
        this.set(3, 2, 0, Blocks.GLASS_PANE);
        this.roof(3, 2, 4, this.palette.planks);
        this.bed(-1, -1, Direction.WEST, Blocks.YELLOW_BED);
        this.set(2, 1, -1, Blocks.CRAFTING_TABLE);
        this.set(1, 1, -1, facing(Blocks.SMOKER, Direction.SOUTH));
        this.set(2, 1, 1, Blocks.COMPOSTER);
        this.set(0, 1, -1, Blocks.AIR);
        this.set(0, 4, 0, this.palette.planks);
        this.lantern(0, 3, 0, true);
        this.set(-1, 0, 3, stairs(this.palette.brickStairs, Direction.NORTH));
        this.set(0, 0, 3, this.palette.foundation);
        this.set(1, 0, 3, stairs(this.palette.brickStairs, Direction.NORTH));
        this.workplace = new BlockPos(0, 1, 0);
    }

    private void watchtower() {
        this.fill(-2, 0, -2, 2, 0, 2, this.palette.foundation);
        this.walls(2, 2, 1, 3, this.palette.bricks);
        this.walls(2, 2, 4, 6, this.palette.planks);
        this.corners(2, 2, 1, 8, this.palette.log);
        this.door(0, 2, Direction.NORTH);
        this.set(0, 5, -2, Blocks.GLASS_PANE);
        this.set(0, 5, 2, Blocks.GLASS_PANE);
        this.set(-2, 5, 0, Blocks.GLASS_PANE);
        this.set(2, 5, 0, Blocks.GLASS_PANE);
        // The platform at the top sticks out by one block.
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                this.set(x, 7, z, this.palette.planks);
                boolean edge = Math.abs(x) == 3 || Math.abs(z) == 3;
                if (edge) {
                    this.set(x, 8, z, this.palette.fence);
                }
            }
        }
        this.corners(2, 2, 8, 10, this.palette.log);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                int ring = Math.max(Math.abs(x), Math.abs(z));
                if (ring == 3) {
                    this.set(x, 11, z, this.palette.slab.defaultBlockState());
                } else {
                    this.set(x, 11, z, this.palette.planks);
                    if (ring <= 1) {
                        this.set(x, 12, z, this.palette.slab.defaultBlockState());
                    }
                }
            }
        }
        for (int y = 1; y <= 7; y++) {
            this.set(-1, y, -1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
        }
        this.set(1, 1, -1, Blocks.FLETCHING_TABLE);
        this.set(1, 1, 1, Blocks.HAY_BLOCK);
        this.set(1, 1, 0, Blocks.TARGET);
        this.lantern(0, 10, 0, true);
        this.lantern(1, 6, 1, true);
        this.workplace = new BlockPos(0, 1, 1);
    }

    private void archive() {
        this.fill(-4, 0, -3, 4, 0, 3, this.palette.bricks);
        this.walls(4, 3, 1, 4, this.palette.bricks);
        this.corners(4, 3, 1, 4, this.palette.log);
        this.door(0, 3, Direction.NORTH);
        for (int x : new int[] {-2, 2}) {
            for (int y = 2; y <= 3; y++) {
                this.set(x, y, 3, Blocks.BLUE_STAINED_GLASS_PANE);
                this.set(x, y, -3, Blocks.BLUE_STAINED_GLASS_PANE);
            }
        }
        this.fill(-4, 2, 0, -4, 3, 0, Blocks.PURPLE_STAINED_GLASS_PANE);
        this.fill(4, 2, 0, 4, 3, 0, Blocks.PURPLE_STAINED_GLASS_PANE);
        this.roof(4, 3, 5, this.palette.bricks);
        this.fill(-3, 1, -2, -3, 3, -1, Blocks.BOOKSHELF);
        this.fill(3, 1, -2, 3, 3, -1, Blocks.BOOKSHELF);
        this.fill(-3, 1, 1, -3, 2, 2, Blocks.BOOKSHELF);
        this.fill(3, 1, 1, 3, 2, 2, Blocks.BOOKSHELF);
        this.set(0, 1, -2, facing(Blocks.LECTERN, Direction.SOUTH));
        this.set(-1, 1, -2, Blocks.CARTOGRAPHY_TABLE);
        this.set(1, 1, -2, Blocks.AMETHYST_BLOCK);
        this.set(1, 2, -2, Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        for (int x = -3; x <= 3; x++) {
            this.set(x, 5, 0, this.palette.log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        }
        this.lantern(-2, 4, 0, true);
        this.lantern(2, 4, 0, true);
        for (int x = -1; x <= 1; x++) {
            for (int z = 0; z <= 1; z++) {
                this.set(x, 1, z, Blocks.PURPLE_CARPET);
            }
        }
        this.workplace = new BlockPos(0, 1, -1);
    }

    private void barracks() {
        this.fill(-3, 0, -2, 3, 0, 2, this.palette.foundation);
        this.walls(3, 2, 1, 3, this.palette.bricks);
        this.corners(3, 2, 1, 3, this.palette.log);
        this.door(0, 2, Direction.NORTH);
        this.set(-2, 2, 2, this.palette.wall);
        this.set(2, 2, 2, this.palette.wall);
        this.set(-3, 2, 0, this.palette.wall);
        this.set(3, 2, 0, this.palette.wall);
        this.roof(3, 2, 4, this.palette.planks);
        this.bed(-1, -1, Direction.WEST, Blocks.RED_BED);
        this.bed(-1, 1, Direction.WEST, Blocks.RED_BED);
        this.set(2, 1, -1, facing(Blocks.STONECUTTER, Direction.SOUTH));
        this.set(1, 1, -1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        this.set(2, 1, 1, Blocks.TARGET);
        this.set(0, 4, 0, this.palette.planks);
        this.lantern(0, 3, 0, true);
        this.workplace = new BlockPos(0, 1, 0);
    }

    private void monument() {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                int ring = Math.max(Math.abs(x), Math.abs(z));
                this.set(x, 0, z, ring == 3 ? this.palette.foundation : this.palette.bricks);
                if (ring == 2) {
                    boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
                    Direction ascending = Math.abs(x) == 2 ? x > 0 ? Direction.WEST : Direction.EAST : z > 0 ? Direction.NORTH : Direction.SOUTH;
                    this.set(x, 1, z, corner ? this.palette.bricks.defaultBlockState() : stairs(this.palette.brickStairs, ascending));
                    if (corner) {
                        this.set(x, 2, z, this.palette.wall);
                        this.lantern(x, 3, z, false);
                    }
                } else if (ring < 2) {
                    this.set(x, 1, z, this.palette.bricks);
                }
            }
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            this.set(side.getStepX(), 2, side.getStepZ(), stairs(this.palette.brickStairs, side.getOpposite()));
        }
        this.fill(0, 2, 0, 0, 5, 0, this.palette.bricks);
        this.set(0, 4, 0, Blocks.GOLD_BLOCK);
        this.set(0, 6, 0, Blocks.AMETHYST_BLOCK);
        this.set(0, 7, 0, Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        this.workplace = new BlockPos(0, 1, 3);
    }
}
