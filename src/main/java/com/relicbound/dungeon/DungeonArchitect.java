package com.relicbound.dungeon;

import com.relicbound.Relicbound;
import com.relicbound.block.DartLauncherBlock;
import com.relicbound.block.FlameVentBlock;
import com.relicbound.block.ModBlocks;
import com.relicbound.block.RuneBarrierBlock;
import com.relicbound.dungeon.DungeonLayout.Gate;
import com.relicbound.dungeon.DungeonLayout.Link;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;

/** Turns a map into rooms made of blocks: walls and passages first, then whatever makes each room special. */
final class DungeonArchitect {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    /** Solid blocks below the floor, so that hazards have a bottom. */
    private static final int FOUNDATION = 3;

    private final DungeonLayout layout;
    private final DungeonDifficulty difficulty;
    private final DungeonTheme theme;
    private final long seed;
    private final RandomSource random;
    private final DungeonCanvas canvas = new DungeonCanvas();

    private DungeonArchitect(DungeonLayout layout, DungeonType type, DungeonDifficulty difficulty, long seed) {
        this.layout = layout;
        this.difficulty = difficulty;
        this.theme = DungeonTheme.of(type);
        this.seed = seed;
        this.random = RandomSource.create(seed + 1);
    }

    static DungeonCanvas draw(DungeonLayout layout, DungeonType type, DungeonDifficulty difficulty, long seed) {
        DungeonArchitect architect = new DungeonArchitect(layout, type, difficulty, seed);
        layout.rooms().forEach(architect::buildShell);
        layout.rooms().forEach(architect::furnish);
        // Passages come last, so nothing can stand in a doorway.
        layout.links().forEach(architect::buildPassage);
        return architect.canvas;
    }

    // --- Walls and passages ----------------------------------------------------------------------------------------

    private void buildShell(DungeonRoom room) {
        BlockPos center = room.center();
        int wall = room.radius() + 1;
        int ceiling = room.height() + 1;
        this.canvas.fill(center.offset(-wall, -FOUNDATION, -wall), center.offset(wall, ceiling, wall), this.theme.wall());
        this.canvas.fill(center.offset(-room.radius(), 1, -room.radius()), center.offset(room.radius(), room.height(), room.radius()), AIR);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-room.radius(), 0, -room.radius()), center.offset(room.radius(), 0, room.radius()))) {
            this.canvas.set(pos, this.theme.randomFloor(this.random));
        }
        if (room.type() == DungeonRoom.Type.SECRET) {
            this.canvas.set(center.above(ceiling), this.theme.lamp());
            return;
        }

        int spacing = room.type() == DungeonRoom.Type.BOSS ? 5 : 4;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int across = -room.radius(); across <= room.radius(); across++) {
                this.canvas.set(room.toward(side, wall, across, 1), this.theme.trim());
                boolean pillar = Math.abs(across) == room.radius() || Math.floorMod(across, spacing) == spacing / 2 && Math.abs(across) > 2;
                if (pillar) {
                    this.canvas.fill(room.toward(side, wall, across, 1), room.toward(side, wall, across, room.height()), this.theme.pillar());
                    this.canvas.set(room.toward(side, wall, across, 4), this.theme.lamp());
                }
            }
        }
        int lamps = room.radius() / 2 + 1;
        for (int x = -lamps; x <= lamps; x += 2 * lamps) {
            for (int z = -lamps; z <= lamps; z += 2 * lamps) {
                this.canvas.set(center.offset(x, room.height(), z), this.theme.hangingLamp());
            }
        }
    }

    private void buildPassage(Link link) {
        DungeonRoom from = this.layout.rooms().get(link.from());
        DungeonRoom to = this.layout.rooms().get(link.to());
        int start = this.layout.wallDistance(link, from);
        int end = this.layout.wallDistance(link, to);
        for (int distance = start; distance <= end; distance++) {
            boolean between = distance > start && distance < end;
            for (int across = -2; across <= 2; across++) {
                boolean open = Math.abs(across) <= 1;
                if (between) {
                    this.canvas.fill(from.toward(link.side(), distance, across, -FOUNDATION),
                        from.toward(link.side(), distance, across, DungeonLayout.DOOR_HEIGHT + 1), this.theme.wall());
                }
                if (open) {
                    this.canvas.set(from.toward(link.side(), distance, across, 0), this.theme.randomFloor(this.random));
                    this.canvas.fill(from.toward(link.side(), distance, across, 1), from.toward(link.side(), distance, across, DungeonLayout.DOOR_HEIGHT), AIR);
                } else if (!between && link.gate() != Gate.CRACKED) {
                    // Frames the doorway.
                    this.canvas.fill(from.toward(link.side(), distance, across, 1), from.toward(link.side(), distance, across, DungeonLayout.DOOR_HEIGHT), this.theme.pillar());
                }
            }
        }
        this.canvas.set(from.toward(link.side(), (start + end) / 2, 0, DungeonLayout.DOOR_HEIGHT + 1), this.theme.lamp());
        // Nothing may block the way right behind a door.
        for (int inside = 1; inside <= 2; inside++) {
            this.clearFloor(from, link.side(), start - inside);
            this.clearFloor(from, link.side(), end + inside);
        }

        switch (link.gate()) {
            case OPEN -> {
            }
            case SEALED -> this.close(link, to, ModBlocks.RUNE_BARRIER.get().defaultBlockState().setValue(RuneBarrierBlock.SEALED, true));
            case VAULT -> this.close(link, to, ModBlocks.VAULT_DOOR.get().defaultBlockState());
            case CRACKED -> {
                // From outside only the cracks give it away, so the wall keeps its trim everywhere else.
                this.close(link, from, this.theme.cracked());
                this.canvas.fill(from.toward(link.side(), start, -1, DungeonLayout.DOOR_HEIGHT), from.toward(link.side(), start, 1, DungeonLayout.DOOR_HEIGHT), this.theme.wall());
            }
        }
    }

    private void clearFloor(DungeonRoom from, Direction side, int distance) {
        for (int across = -1; across <= 1; across++) {
            this.canvas.set(from.toward(side, distance, across, 0), this.theme.randomFloor(this.random));
            this.canvas.fill(from.toward(side, distance, across, 1), from.toward(side, distance, across, 3), AIR);
        }
    }

    private void close(Link link, DungeonRoom room, BlockState state) {
        this.layout.doorway(link, room).forEach(pos -> this.canvas.set(pos, state));
    }

    // --- Rooms -----------------------------------------------------------------------------------------------------

    private void furnish(DungeonRoom room) {
        switch (room.type()) {
            case ENTRANCE -> this.furnishEntrance(room);
            case COMBAT -> this.furnishArena(room, this.random.nextInt(5));
            case ELITE -> {
                this.furnishArena(room, 0);
                this.ring(room, room.radius() - 1, this.theme.trim());
            }
            case TRAP -> this.furnishTraps(room);
            case PUZZLE -> this.furnishPuzzle(room);
            case VAULT -> this.furnishVault(room);
            case SECRET -> {
                Direction back = this.sideWithoutDoor(room);
                this.canvas.chest(room.toward(back, 2, 0, 1), back.getOpposite(), this.loot("secret"));
                this.scatter(room, 4);
            }
            case BOSS -> this.furnishBossRoom(room);
        }
    }

    private void furnishEntrance(DungeonRoom room) {
        BlockPos center = room.center();
        this.canvas.fill(center.offset(-1, 0, -1), center.offset(1, 0, 1), this.theme.trim());
        this.canvas.set(center, this.theme.lamp());
        buildExit(room, this.sideWithoutDoor(room)).forEach(pos -> this.canvas.set(pos, ModBlocks.RIFT.get().defaultBlockState()));
        Direction back = this.sideWithoutDoor(room);
        for (int across = -2; across <= 2; across++) {
            for (int up = 1; up <= 4; up++) {
                if (Math.abs(across) == 2 || up == 4) {
                    this.canvas.set(room.toward(back, room.radius(), across, up), this.theme.pillar());
                }
            }
        }
        this.scatter(room, 5);
    }

    /** The rift that leads out of the dungeon. */
    static List<BlockPos> buildExit(DungeonRoom room, Direction side) {
        return BlockPos.betweenClosedStream(room.toward(side, room.radius(), -1, 1), room.toward(side, room.radius(), 1, 3)).map(BlockPos::immutable).toList();
    }

    /** Every fight takes place in one of these. They all leave the doors and most of the floor free. */
    private void furnishArena(DungeonRoom room, int variant) {
        BlockPos center = room.center();
        switch (variant) {
            case 0 -> {
                for (int x = -4; x <= 4; x += 8) {
                    for (int z = -4; z <= 4; z += 8) {
                        this.canvas.fill(center.offset(x, 1, z), center.offset(x, room.height(), z), this.theme.pillar());
                        this.canvas.set(center.offset(x, 3, z), this.theme.lamp());
                    }
                }
            }
            case 1 -> {
                this.canvas.fill(center.offset(-2, 1, -2), center.offset(2, 1, 2), this.theme.trim());
                this.canvas.fill(center.offset(-1, 2, -1), center.offset(1, 2, 1), this.theme.wall());
                this.canvas.set(center.above(3), this.theme.lamp());
            }
            case 2 -> {
                for (int x = -5; x <= 5; x += 10) {
                    for (int z = -5; z <= 5; z += 10) {
                        for (BlockPos pos : BlockPos.betweenClosed(center.offset(x - 1, 0, z - 1), center.offset(x + 1, 0, z + 1))) {
                            this.hazard(pos);
                        }
                    }
                }
            }
            case 3 -> {
                for (int cover = 0; cover < 6; cover++) {
                    BlockPos pos = center.offset(this.random.nextInt(11) - 5, 1, this.random.nextInt(11) - 5);
                    this.canvas.set(pos, this.theme.cover());
                    this.canvas.set(pos.relative(this.random.nextBoolean() ? Direction.EAST : Direction.SOUTH), this.theme.cover());
                    if (this.random.nextBoolean()) {
                        this.canvas.set(pos.above(), this.theme.cover());
                    }
                }
            }
            default -> {
                // A burning cross with a safe middle. Every arm is short enough to walk around.
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    for (int distance = 2; distance <= 4; distance++) {
                        this.hazard(room.toward(side, distance, distance, 0));
                        this.hazard(room.toward(side, distance, distance - 1, 0));
                    }
                }
            }
        }
        this.scatter(room, 8);
    }

    private void furnishTraps(DungeonRoom room) {
        BlockPos center = room.center();
        int radius = room.radius();
        switch (this.random.nextInt(3)) {
            case 0 -> {
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius + 2, 0, -radius + 2), center.offset(radius - 2, 0, radius - 2))) {
                    if (Math.floorMod(pos.getX() + pos.getZ(), 4) != 0) {
                        this.canvas.set(pos, ModBlocks.SPIKE_TRAP.get().defaultBlockState());
                    }
                }
            }
            case 1 -> {
                // Stepping stones across a pool, with fire coming out of every other one.
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius + 2, 0, -radius + 2), center.offset(radius - 2, 0, radius - 2))) {
                    int x = pos.getX() - center.getX();
                    int z = pos.getZ() - center.getZ();
                    boolean stone = Math.floorMod(x, 3) != 2 && Math.floorMod(z, 3) != 2 || x == 0 || z == 0;
                    if (!stone) {
                        this.hazard(pos);
                    } else if (Math.floorMod(x, 3) == 0 && Math.floorMod(z, 3) == 0) {
                        this.canvas.set(pos, ModBlocks.FLAME_VENT.get().defaultBlockState().setValue(FlameVentBlock.LATE, Math.floorMod(x + z, 2) == 0));
                    }
                }
            }
            default -> {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    for (int across = -radius + 1; across <= radius - 1; across++) {
                        // The middle stays free for a door.
                        if (Math.abs(across) > 2 && Math.floorMod(across, 2) == 0) {
                            this.canvas.set(room.toward(side, radius + 1, across, 2),
                                ModBlocks.DART_LAUNCHER.get().defaultBlockState().setValue(DartLauncherBlock.FACING, side.getOpposite()));
                        }
                    }
                }
                for (int cover = 0; cover < 4; cover++) {
                    BlockPos pos = center.offset(this.random.nextInt(9) - 4, 1, this.random.nextInt(9) - 4);
                    this.canvas.fill(pos, pos.above(), this.theme.cover());
                }
            }
        }
        if (this.layout.linksOf(room).stream().filter(link -> link.gate() != Gate.CRACKED).count() == 1) {
            this.canvas.fill(center.offset(-1, 0, -1), center.offset(1, 0, 1), this.theme.trim());
            this.canvas.fill(center.offset(-1, 1, -1), center.offset(1, 3, 1), AIR);
            this.canvas.chest(center.above(), Direction.NORTH, this.loot("chest"));
        }
    }

    private void furnishPuzzle(DungeonRoom room) {
        Puzzle.of(this.seed, room).draw(this.canvas, room, this.random);
        Direction back = this.sideWithoutDoor(room);
        int wall = room.radius() + 1;
        this.canvas.fill(room.toward(back, wall, -2, 1), room.toward(back, wall, 2, 4), this.theme.pillar());
        this.canvas.fill(room.toward(back, wall + 1, -1, 0), room.toward(back, wall + 2, 1, 4), this.theme.wall());
        this.canvas.chest(room.toward(back, wall + 1, 0, 1), back.getOpposite(), this.loot("chest"));
        this.canvas.set(room.toward(back, wall + 1, 0, 2), AIR);
        this.canvas.set(room.toward(back, wall + 1, 0, 3), this.theme.lamp());
        puzzleBars(room, back).forEach(pos -> this.canvas.set(pos, ModBlocks.RUNE_BARRIER.get().defaultBlockState()));
    }

    static List<BlockPos> puzzleBars(DungeonRoom room, Direction back) {
        return List.of(room.toward(back, room.radius() + 1, 0, 1), room.toward(back, room.radius() + 1, 0, 2));
    }

    private void furnishVault(DungeonRoom room) {
        Direction back = this.sideWithoutDoor(room);
        this.ring(room, room.radius(), Blocks.GOLD_BLOCK.defaultBlockState());
        this.ring(room, 2, this.theme.trim());
        this.canvas.set(room.center(), this.theme.lamp());
        int chests = this.difficulty == DungeonDifficulty.NORMAL ? 2 : 3;
        for (int chest = 0; chest < chests; chest++) {
            int across = chests == 2 ? chest * 4 - 2 : chest * 3 - 3;
            this.canvas.chest(room.toward(back, room.radius(), across, 1), back.getOpposite(), this.loot("vault"));
        }
        for (int corner = -room.radius(); corner <= room.radius(); corner += 2 * room.radius()) {
            this.canvas.set(room.toward(back, room.radius(), corner, 1), Blocks.RAW_GOLD_BLOCK.defaultBlockState());
            this.canvas.set(room.toward(back, room.radius(), corner, 2), Blocks.DECORATED_POT.defaultBlockState());
        }
    }

    private void furnishBossRoom(DungeonRoom room) {
        BlockPos center = room.center();
        for (int x = -9; x <= 9; x += 18) {
            for (int z = -9; z <= 9; z += 18) {
                this.canvas.fill(center.offset(x - 1, 1, z - 1), center.offset(x + 1, 1, z + 1), this.theme.trim());
                this.canvas.fill(center.offset(x, 2, z), center.offset(x, room.height(), z), this.theme.pillar());
                this.canvas.set(center.offset(x, 4, z), this.theme.lamp());
                this.canvas.set(center.offset(x, 9, z), this.theme.lamp());
            }
        }
        this.ring(room, 5, this.theme.trim());
        this.ring(room, 13, this.theme.trim());
        this.canvas.fill(center.offset(-1, 0, -1), center.offset(1, 0, 1), this.theme.trim());
        for (int x = -4; x <= 4; x += 8) {
            for (int z = -4; z <= 4; z += 8) {
                this.canvas.set(center.offset(x, room.height() + 1, z), this.theme.lamp());
            }
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int across = -12; across <= 12; across += 8) {
                this.canvas.set(room.toward(side, room.radius() + 1, across, 8), this.theme.lamp());
            }
        }
    }

    // --- Details ---------------------------------------------------------------------------------------------------

    private void hazard(BlockPos pos) {
        this.canvas.set(pos, this.theme.hazard());
        this.canvas.set(pos.below(), this.theme.hazardBase());
    }

    /** A square line in the floor. */
    private void ring(DungeonRoom room, int radius, BlockState state) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int across = -radius; across <= radius; across++) {
                this.canvas.set(room.toward(side, radius, across, 0), state);
            }
        }
    }

    /** Puts small things along the walls. */
    private void scatter(DungeonRoom room, int count) {
        for (int thing = 0; thing < count; thing++) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
            BlockPos pos = room.toward(side, room.radius(), this.random.nextInt(room.radius() * 2 + 1) - room.radius(), 1);
            if (this.canvas.get(pos).isAir() && Block.isFaceFull(this.canvas.get(pos.below()).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), Direction.UP)) {
                this.canvas.set(pos, this.theme.randomClutter(this.random));
            }
        }
    }

    private Direction sideWithoutDoor(DungeonRoom room) {
        return sideWithoutDoor(this.layout, room);
    }

    /** A wall without a passage. Rooms that use it are dead ends, so there always is one. */
    static Direction sideWithoutDoor(DungeonLayout layout, DungeonRoom room) {
        List<Link> links = layout.linksOf(room);
        if (!links.isEmpty()) {
            // Facing whoever comes in looks best.
            Link link = links.getFirst();
            Direction opposite = link.to() == room.index() ? link.side() : link.side().getOpposite();
            if (links.stream().noneMatch(other -> (other.to() == room.index() ? other.side().getOpposite() : other.side()) == opposite)) {
                return opposite;
            }
        }
        return Direction.Plane.HORIZONTAL.stream()
            .filter(side -> links.stream().noneMatch(link -> (link.to() == room.index() ? link.side().getOpposite() : link.side()) == side))
            .findFirst().orElse(Direction.NORTH);
    }

    private ResourceKey<LootTable> loot(String kind) {
        return ResourceKey.create(Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "dungeon/" + kind + "/" + this.difficulty.getSerializedName()));
    }
}
