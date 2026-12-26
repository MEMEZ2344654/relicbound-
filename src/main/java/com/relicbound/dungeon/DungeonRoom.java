package com.relicbound.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * One room on a dungeon's map. Positions are relative to the corner of the dungeon.
 *
 * @param cells how many map cells it covers in each direction: 2 for the boss room, otherwise 1
 * @param depth rooms between it and the entrance
 */
public record DungeonRoom(int index, Type type, int cellX, int cellZ, int cells, int depth) {
    public enum Type {
        ENTRANCE(5, 7),
        COMBAT(7, 7),
        ELITE(7, 8),
        TRAP(7, 7),
        PUZZLE(6, 7),
        VAULT(5, 6),
        SECRET(3, 4),
        BOSS(15, 14);

        private final int radius;
        private final int height;

        Type(int radius, int height) {
            this.radius = radius;
            this.height = height;
        }

        /** Whether its doors close until everything inside is defeated. */
        public boolean isFight() {
            return this == COMBAT || this == ELITE || this == BOSS;
        }

        /** Whether beating it breaks one of the seals on the boss room. */
        public boolean hasSeal() {
            return this == COMBAT || this == ELITE;
        }
    }

    /** From the middle of the room to the last block before the wall. */
    public int radius() {
        return this.type.radius;
    }

    /** Free blocks between floor and ceiling. */
    public int height() {
        return this.type.height;
    }

    /** The middle of the floor. */
    public BlockPos center() {
        int half = this.cells * DungeonLayout.CELL / 2;
        return new BlockPos(this.cellX * DungeonLayout.CELL + half, DungeonLayout.FLOOR, this.cellZ * DungeonLayout.CELL + half);
    }

    /** A block seen from the middle: so far toward {@code side}, so far to the right of that, and so far up. */
    public BlockPos toward(Direction side, int distance, int right, int up) {
        return this.center().relative(side, distance).relative(side.getClockWise(), right).above(up);
    }

    /** The space inside the walls. */
    public AABB interior() {
        BlockPos center = this.center();
        int radius = this.radius();
        return new AABB(center.getX() - radius, center.getY() + 1, center.getZ() - radius,
            center.getX() + radius + 1, center.getY() + 1 + this.height(), center.getZ() + radius + 1);
    }
}
