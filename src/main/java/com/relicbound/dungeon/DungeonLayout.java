package com.relicbound.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * The map of a dungeon: which rooms there are and how they connect. The same seed always gives the same map, so only the
 * seed has to be saved.
 */
public final class DungeonLayout {
    /** Raise this when maps come out differently than before. Dungeons that are still open are closed then. */
    public static final int VERSION = 1;

    /** Blocks along one side of a map cell. */
    public static final int CELL = 21;
    /** Cells along one side of the map. */
    public static final int GRID = 7;
    public static final int SIZE = CELL * GRID;
    /** Height of the floor blocks. */
    public static final int FLOOR = 64;
    public static final int DOOR_HEIGHT = 4;

    private static final int MIN_BOSS_DEPTH = 3;
    private static final int MIN_SEALS = 3;
    private static final int MAX_ATTEMPTS = 1000;
    private static final float DEEPER_CHANCE = 0.55F;
    private static final float LOOP_CHANCE = 0.3F;

    /** What closes a passage. */
    public enum Gate {
        OPEN,
        /** The boss door, open once all seals are broken. */
        SEALED,
        /** Needs a vault key. */
        VAULT,
        /** A cracked wall with a secret room behind it. */
        CRACKED
    }

    /** A passage from one room to the next, on the given side of the first. */
    public record Link(int from, int to, Direction side, Gate gate) {
    }

    private final List<DungeonRoom> rooms;
    private final List<Link> links;

    private DungeonLayout(List<DungeonRoom> rooms, List<Link> links) {
        this.rooms = List.copyOf(rooms);
        this.links = List.copyOf(links);
    }

    public List<DungeonRoom> rooms() {
        return this.rooms;
    }

    public List<Link> links() {
        return this.links;
    }

    public List<Link> linksOf(DungeonRoom room) {
        return this.links.stream().filter(link -> link.from == room.index() || link.to == room.index()).toList();
    }

    public DungeonRoom entrance() {
        return this.rooms.getFirst();
    }

    public DungeonRoom boss() {
        return this.rooms.stream().filter(room -> room.type() == DungeonRoom.Type.BOSS).findFirst().orElseThrow();
    }

    public int seals() {
        return (int) this.rooms.stream().filter(room -> room.type().hasSeal()).count();
    }

    /** The blocks of a passage's opening in the wall of one of its two rooms. */
    public List<BlockPos> doorway(Link link, DungeonRoom room) {
        // Passages run along the middle of the first room. Only the boss room is wider, and it always comes second.
        BlockPos start = this.rooms.get(link.from).center();
        int distance = wallDistance(link, room);
        List<BlockPos> blocks = new ArrayList<>(3 * DOOR_HEIGHT);
        for (int across = -1; across <= 1; across++) {
            for (int up = 1; up <= DOOR_HEIGHT; up++) {
                blocks.add(start.relative(link.side, distance).relative(link.side.getClockWise(), across).above(up));
            }
        }
        return blocks;
    }

    /** Blocks from the middle of the passage's first room to the wall of one of its two rooms. */
    int wallDistance(Link link, DungeonRoom room) {
        if (room.index() == link.from) {
            return room.radius() + 1;
        }
        BlockPos start = this.rooms.get(link.from).center();
        BlockPos end = room.center();
        int between = Math.abs(link.side.getAxis().choose(end.getX() - start.getX(), 0, end.getZ() - start.getZ()));
        return between - room.radius() - 1;
    }

    // --- Creating a map --------------------------------------------------------------------------------------------

    public static DungeonLayout create(long seed, DungeonDifficulty difficulty) {
        RandomSource random = RandomSource.create(seed);
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            DungeonLayout layout = new Draft(random, difficulty).finish();
            if (layout != null) {
                return layout;
            }
        }
        throw new IllegalStateException("Could not create a dungeon from seed " + seed);
    }

    /** A map in the making. Most mistakes are easier to throw away than to repair, so {@link #finish} may give up. */
    private static final class Draft {
        private record Cell(int x, int z, int parent, @Nullable Direction side, int depth) {
        }

        private static final int FREE = -1;

        private final RandomSource random;
        private final DungeonDifficulty difficulty;
        private final int[][] grid = new int[GRID][GRID];
        private final List<Cell> cells = new ArrayList<>();

        Draft(RandomSource random, DungeonDifficulty difficulty) {
            this.random = random;
            this.difficulty = difficulty;
            for (int[] row : this.grid) {
                Arrays.fill(row, FREE);
            }
        }

        private boolean isFree(int x, int z) {
            return x >= 0 && z >= 0 && x < GRID && z < GRID && this.grid[x][z] == FREE;
        }

        private void add(int x, int z, int parent, @Nullable Direction side, int depth) {
            this.grid[x][z] = this.cells.size();
            this.cells.add(new Cell(x, z, parent, side, depth));
        }

        private int children(int index) {
            return (int) this.cells.stream().filter(cell -> cell.parent == index).count();
        }

        @Nullable DungeonLayout finish() {
            this.add(1 + this.random.nextInt(GRID - 2), 0, FREE, null, 0);
            for (int tries = 0; this.cells.size() < this.difficulty.rooms(); tries++) {
                if (tries > 200) {
                    return null;
                }
                this.grow();
            }

            int gatekeeper = FREE;
            Cell boss = null;
            for (int index : this.deepestFirst()) {
                boss = this.placeBoss(index);
                if (boss != null) {
                    gatekeeper = index;
                    break;
                }
            }
            if (boss == null || this.cells.get(gatekeeper).depth < MIN_BOSS_DEPTH) {
                return null;
            }

            DungeonRoom.Type[] types = this.chooseTypes(gatekeeper);
            if (types == null) {
                return null;
            }
            List<DungeonRoom> rooms = new ArrayList<>();
            List<Link> links = new ArrayList<>();
            for (int index = 0; index < this.cells.size(); index++) {
                Cell cell = this.cells.get(index);
                rooms.add(new DungeonRoom(index, types[index], cell.x, cell.z, 1, cell.depth));
                if (cell.side != null) {
                    links.add(new Link(cell.parent, index, cell.side, types[index] == DungeonRoom.Type.VAULT ? Gate.VAULT : Gate.OPEN));
                }
            }
            this.addLoops(rooms, links);
            rooms.add(new DungeonRoom(rooms.size(), DungeonRoom.Type.BOSS, boss.x, boss.z, 2, boss.depth));
            links.add(new Link(gatekeeper, rooms.getLast().index(), boss.side, Gate.SEALED));
            return this.addSecrets(rooms, links) ? new DungeonLayout(rooms, links) : null;
        }

        /** Adds a room next to an existing one, more often than not next to the newest. */
        private void grow() {
            int parent = this.random.nextFloat() < DEEPER_CHANCE ? this.cells.size() - 1 : this.random.nextInt(this.cells.size());
            if (parent == 0 && this.cells.size() > 1) {
                return;
            }
            Cell cell = this.cells.get(parent);
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
            int x = cell.x + side.getStepX();
            int z = cell.z + side.getStepZ();
            if (this.isFree(x, z)) {
                this.add(x, z, parent, side, cell.depth + 1);
            }
        }

        private List<Integer> deepestFirst() {
            List<Integer> order = new ArrayList<>();
            for (int index = 1; index < this.cells.size(); index++) {
                order.add(index);
            }
            order.sort(Comparator.comparingInt((Integer index) -> -this.cells.get(index).depth));
            return order;
        }

        /** Finds a free square of two by two cells next to a room. */
        private @Nullable Cell placeBoss(int parent) {
            Cell cell = this.cells.get(parent);
            for (Direction side : Direction.Plane.HORIZONTAL.shuffledCopy(this.random)) {
                for (int shift = 0; shift >= -1; shift--) {
                    int x = cell.x + (side == Direction.WEST ? -2 : side == Direction.EAST ? 1 : shift);
                    int z = cell.z + (side == Direction.NORTH ? -2 : side == Direction.SOUTH ? 1 : shift);
                    if (this.isFree(x, z) && this.isFree(x + 1, z) && this.isFree(x, z + 1) && this.isFree(x + 1, z + 1)) {
                        for (int covered = 0; covered < 4; covered++) {
                            this.grid[x + covered % 2][z + covered / 2] = Integer.MAX_VALUE;
                        }
                        return new Cell(x, z, parent, side, cell.depth + 1);
                    }
                }
            }
            return null;
        }

        /** Dead ends become the vault, puzzles and trapped treasure. Everything on the way is a fight or full of traps. */
        private DungeonRoom.Type @Nullable [] chooseTypes(int gatekeeper) {
            DungeonRoom.Type[] types = new DungeonRoom.Type[this.cells.size()];
            types[0] = DungeonRoom.Type.ENTRANCE;
            types[gatekeeper] = DungeonRoom.Type.ELITE;
            int deadEnds = 0;
            for (int index : this.deepestFirst()) {
                if (index != gatekeeper && this.children(index) == 0) {
                    types[index] = deadEnds == 0 ? DungeonRoom.Type.VAULT : deadEnds % 2 == 1 ? DungeonRoom.Type.PUZZLE : DungeonRoom.Type.TRAP;
                    deadEnds++;
                }
            }
            int fights = 1;
            int onTheWay = 0;
            for (int index = 1; index < types.length; index++) {
                if (types[index] == null) {
                    types[index] = onTheWay++ % 3 == 1 ? DungeonRoom.Type.TRAP : DungeonRoom.Type.COMBAT;
                    fights += types[index] == DungeonRoom.Type.COMBAT ? 1 : 0;
                }
            }
            boolean hasTraps = Arrays.asList(types).contains(DungeonRoom.Type.TRAP);
            return deadEnds >= 2 && fights >= MIN_SEALS && hasTraps ? types : null;
        }

        /** Connects some neighboring rooms, so that the map is not just a tree. */
        private void addLoops(List<DungeonRoom> rooms, List<Link> links) {
            for (DungeonRoom room : List.copyOf(rooms)) {
                for (Direction side : List.of(Direction.EAST, Direction.SOUTH)) {
                    int x = room.cellX() + side.getStepX();
                    int z = room.cellZ() + side.getStepZ();
                    int neighbor = x < GRID && z < GRID ? this.grid[x][z] : FREE;
                    if (neighbor < 0 || neighbor >= rooms.size() || !canLoop(room) || !canLoop(rooms.get(neighbor))
                        || links.stream().anyMatch(link -> link.from == room.index() && link.to == neighbor || link.from == neighbor && link.to == room.index())) {
                        continue;
                    }
                    if (this.random.nextFloat() < LOOP_CHANCE) {
                        links.add(new Link(room.index(), neighbor, side, Gate.OPEN));
                    }
                }
            }
        }

        private static boolean canLoop(DungeonRoom room) {
            return room.type() == DungeonRoom.Type.COMBAT || room.type() == DungeonRoom.Type.TRAP;
        }

        private boolean addSecrets(List<DungeonRoom> rooms, List<Link> links) {
            int wanted = 1 + this.difficulty.ordinal() / 2;
            int placed = 0;
            for (int tries = 0; tries < 100 && placed < wanted; tries++) {
                DungeonRoom room = rooms.get(this.random.nextInt(this.cells.size()));
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
                int x = room.cellX() + side.getStepX();
                int z = room.cellZ() + side.getStepZ();
                if (canLoop(room) && this.isFree(x, z)) {
                    this.grid[x][z] = rooms.size();
                    rooms.add(new DungeonRoom(rooms.size(), DungeonRoom.Type.SECRET, x, z, 1, room.depth() + 1));
                    links.add(new Link(room.index(), rooms.getLast().index(), side, Gate.CRACKED));
                    placed++;
                }
            }
            return placed == wanted;
        }
    }
}
