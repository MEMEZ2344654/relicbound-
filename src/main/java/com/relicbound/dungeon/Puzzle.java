package com.relicbound.dungeon;

import com.relicbound.block.GlyphStoneBlock;
import com.relicbound.block.ModBlocks;
import com.relicbound.block.RuneTileBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** The kinds of puzzles in puzzle rooms. Solving one opens the bars in front of a chest. */
enum Puzzle {
    /** Nine tiles. Touching one switches it and its neighbors. All must be lit. */
    LIGHTS,
    /** Four stones that must show the same glyph as the wall behind them. */
    GLYPHS,
    /** Four tiles light up one after another and must be touched in the same order. */
    ECHO;

    private static final int LIGHTS_PRESSES = 4;

    static Puzzle of(long seed, DungeonRoom room) {
        return values()[(int) Math.floorMod(seed + room.index() * 31L, (long) values().length)];
    }

    Component hint() {
        return Component.translatable("gui.relicbound.puzzle." + this.name().toLowerCase(Locale.ROOT));
    }

    /** Where the parts that players touch are, relative to the dungeon's corner. */
    List<BlockPos> parts(DungeonRoom room) {
        List<BlockPos> parts = new ArrayList<>();
        switch (this) {
            case LIGHTS -> {
                for (int part = 0; part < 9; part++) {
                    parts.add(room.center().offset(part % 3 - 1, 0, part / 3 - 1));
                }
            }
            case GLYPHS -> Direction.Plane.HORIZONTAL.forEach(side -> parts.add(room.toward(side, 4, 3, 1)));
            case ECHO -> Direction.Plane.HORIZONTAL.forEach(side -> parts.add(room.toward(side, 3, 0, 0)));
        }
        return parts;
    }

    void draw(DungeonCanvas canvas, DungeonRoom room, RandomSource random) {
        List<BlockPos> parts = this.parts(room);
        switch (this) {
            case LIGHTS -> {
                boolean[] lit = new boolean[9];
                Arrays.fill(lit, true);
                // Mixing up the solution the way players do makes sure that there is a way back.
                List<Integer> presses = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8));
                for (int press = 0; press < LIGHTS_PRESSES; press++) {
                    int pressed = presses.remove(random.nextInt(presses.size()));
                    for (int part = 0; part < 9; part++) {
                        lit[part] ^= areNeighbors(pressed, part);
                    }
                }
                for (int part = 0; part < 9; part++) {
                    canvas.set(parts.get(part), tile(lit[part]));
                }
            }
            case GLYPHS -> {
                List<Direction> sides = Direction.Plane.HORIZONTAL.stream().toList();
                for (int part = 0; part < parts.size(); part++) {
                    int glyph = random.nextInt(GlyphStoneBlock.GLYPHS);
                    int shown = (glyph + 1 + random.nextInt(GlyphStoneBlock.GLYPHS - 1)) % GlyphStoneBlock.GLYPHS;
                    canvas.set(room.toward(sides.get(part), room.radius() + 1, 3, 3), stone(glyph, true));
                    canvas.set(parts.get(part), stone(shown, false));
                }
            }
            case ECHO -> parts.forEach(pos -> canvas.set(pos, tile(false)));
        }
    }

    static boolean areNeighbors(int pressed, int part) {
        return Math.abs(pressed % 3 - part % 3) + Math.abs(pressed / 3 - part / 3) <= 1;
    }

    static BlockState tile(boolean lit) {
        return ModBlocks.RUNE_TILE.get().defaultBlockState().setValue(RuneTileBlock.LIT, lit);
    }

    private static BlockState stone(int glyph, boolean fixed) {
        return ModBlocks.GLYPH_STONE.get().defaultBlockState().setValue(GlyphStoneBlock.GLYPH, glyph).setValue(GlyphStoneBlock.FIXED, fixed);
    }

    /** Reads the solution from the world. Only for puzzles whose state is in their blocks. */
    boolean isSolved(Level level, BlockPos origin, DungeonRoom room) {
        List<BlockPos> parts = this.parts(room);
        return switch (this) {
            case LIGHTS -> parts.stream().allMatch(pos -> isLit(level.getBlockState(pos.offset(origin))));
            case GLYPHS -> {
                List<Direction> sides = Direction.Plane.HORIZONTAL.stream().toList();
                for (int part = 0; part < parts.size(); part++) {
                    BlockState shown = level.getBlockState(parts.get(part).offset(origin));
                    BlockState wanted = level.getBlockState(room.toward(sides.get(part), room.radius() + 1, 3, 3).offset(origin));
                    if (!shown.hasProperty(GlyphStoneBlock.GLYPH) || !wanted.hasProperty(GlyphStoneBlock.GLYPH)
                        || !shown.getValue(GlyphStoneBlock.GLYPH).equals(wanted.getValue(GlyphStoneBlock.GLYPH))) {
                        yield false;
                    }
                }
                yield true;
            }
            case ECHO -> false;
        };
    }

    static boolean isLit(BlockState state) {
        return state.hasProperty(RuneTileBlock.LIT) && state.getValue(RuneTileBlock.LIT);
    }
}
