package com.relicbound.realm;

import com.relicbound.block.ModBlocks;
import com.relicbound.block.RiftPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * An upright rectangle of rift stone around an opening. The corners do not matter.
 *
 * @param corner the lowest block of the opening, at its western or northern end
 */
public record RiftFrame(BlockPos corner, Direction.Axis axis, int width, int height) {
    private static final int MIN_WIDTH = 2;
    private static final int MIN_HEIGHT = 3;
    private static final int MAX_SIZE = 9;

    private static Direction along(Direction.Axis axis) {
        return axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
    }

    private static boolean isOpen(BlockState state) {
        return state.isAir() || state.is(ModBlocks.RIFT_PORTAL.get());
    }

    private static boolean isFrame(BlockState state) {
        return state.is(ModBlocks.RIFT_STONE.get());
    }

    /** Finds the frame around a block of its opening. */
    public static @Nullable RiftFrame around(BlockGetter level, BlockPos inside, Direction.Axis axis) {
        if (!isOpen(level.getBlockState(inside))) {
            return null;
        }
        Direction along = along(axis);
        BlockPos corner = reach(level, reach(level, inside, Direction.DOWN), along.getOpposite());
        int width = length(level, corner, along);
        int height = length(level, corner, Direction.UP);
        if (width < MIN_WIDTH || height < MIN_HEIGHT || width > MAX_SIZE || height > MAX_SIZE) {
            return null;
        }
        RiftFrame frame = new RiftFrame(corner.immutable(), axis, width, height);
        return frame.isComplete(level) ? frame : null;
    }

    /** Finds an unlit or lit frame next to a rift stone. */
    public static @Nullable RiftFrame near(BlockGetter level, BlockPos stone) {
        for (Direction side : Direction.values()) {
            for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) {
                RiftFrame frame = around(level, stone.relative(side), axis);
                if (frame != null) {
                    return frame;
                }
            }
        }
        return null;
    }

    private static BlockPos reach(BlockGetter level, BlockPos from, Direction direction) {
        BlockPos pos = from;
        for (int step = 0; step <= MAX_SIZE && isOpen(level.getBlockState(pos.relative(direction))); step++) {
            pos = pos.relative(direction);
        }
        return pos;
    }

    private static int length(BlockGetter level, BlockPos from, Direction direction) {
        int length = 0;
        while (length <= MAX_SIZE && isOpen(level.getBlockState(from.relative(direction, length)))) {
            length++;
        }
        return length;
    }

    public boolean isComplete(BlockGetter level) {
        Direction along = along(this.axis);
        for (int x = -1; x <= this.width; x++) {
            for (int y = -1; y <= this.height; y++) {
                boolean side = x < 0 || x == this.width;
                boolean end = y < 0 || y == this.height;
                BlockState state = level.getBlockState(this.corner.relative(along, x).above(y));
                if (side != end && !isFrame(state) || !side && !end && !isOpen(state)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isLit(BlockGetter level) {
        return level.getBlockState(this.corner).is(ModBlocks.RIFT_PORTAL.get());
    }

    /** Fills the opening. */
    public void light(LevelAccessor level, Realm realm) {
        BlockState portal = ModBlocks.RIFT_PORTAL.get().defaultBlockState().setValue(RiftPortalBlock.AXIS, this.axis).setValue(RiftPortalBlock.REALM, realm);
        for (int x = 0; x < this.width; x++) {
            for (int y = 0; y < this.height; y++) {
                // Neighbors must not check the frame before the opening is full.
                level.setBlock(this.corner.relative(along(this.axis), x).above(y), portal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /** Puts up a new portal, on a floor of its own if needed. */
    static RiftFrame build(Level level, BlockPos corner, Direction.Axis axis, Realm realm, BlockState floor) {
        Direction along = along(axis);
        Direction across = along.getClockWise();
        for (int x = -2; x <= 3; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos column = corner.relative(along, x).relative(across, z);
                if (!level.getBlockState(column.below()).isFaceSturdy(level, column.below(), Direction.UP)) {
                    level.setBlockAndUpdate(column.below(), floor);
                }
                for (int y = 0; y <= 4; y++) {
                    if (!level.isEmptyBlock(column.above(y))) {
                        level.setBlock(column.above(y), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }
        RiftFrame frame = new RiftFrame(corner.immutable(), axis, MIN_WIDTH, MIN_HEIGHT);
        BlockState stone = ModBlocks.RIFT_STONE.get().defaultBlockState();
        for (int x = -1; x <= MIN_WIDTH; x++) {
            for (int y = -1; y <= MIN_HEIGHT; y++) {
                if (x < 0 || x == MIN_WIDTH || y < 0 || y == MIN_HEIGHT) {
                    level.setBlockAndUpdate(corner.relative(along, x).above(y), stone);
                }
            }
        }
        frame.light(level, realm);
        return frame;
    }

    /** Where someone steps out: in the middle of the opening. */
    Vec3 exit() {
        double middle = this.width / 2.0;
        return this.axis == Direction.Axis.X
            ? new Vec3(this.corner.getX() + middle, this.corner.getY(), this.corner.getZ() + 0.5)
            : new Vec3(this.corner.getX() + 0.5, this.corner.getY(), this.corner.getZ() + middle);
    }
}
