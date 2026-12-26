package com.relicbound.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

import java.util.List;
import java.util.stream.IntStream;

/** Shows a sequence of lights again and again until a player repeats it. A mistake costs a little health. */
final class EchoPuzzle {
    private static final int TICKS_PER_LIGHT = 14;
    private static final int LIT_TICKS = 9;
    private static final int PAUSE_TICKS = 70;
    /** How long the show waits after a player's last touch. */
    private static final int PATIENCE_TICKS = 100;
    private static final float[] PITCHES = {0.7F, 0.9F, 1.1F, 1.4F};

    private final List<BlockPos> tiles;
    private final BlockPos center;
    private final List<Integer> sequence;
    private int clock;
    private int repeated;

    EchoPuzzle(DungeonRun run, DungeonRoom room, int length, RandomSource random) {
        this.tiles = Puzzle.ECHO.parts(room).stream().map(pos -> pos.offset(run.origin())).toList();
        this.center = room.center().offset(run.origin());
        this.sequence = IntStream.generate(() -> random.nextInt(this.tiles.size())).limit(length).boxed().toList();
    }

    List<Integer> sequence() {
        return this.sequence;
    }

    void tick(ServerLevel level, List<ServerPlayer> players) {
        if (players.stream().noneMatch(player -> player.blockPosition().closerThan(this.center, 12.0))) {
            return;
        }
        this.clock++;
        if (this.clock < 0) {
            return;
        }
        this.repeated = 0;
        int step = this.clock / TICKS_PER_LIGHT;
        int within = this.clock % TICKS_PER_LIGHT;
        if (step < this.sequence.size()) {
            int tile = this.sequence.get(step);
            if (within == 0) {
                this.light(level, tile, true);
                this.play(level, tile);
            } else if (within == LIT_TICKS) {
                this.light(level, tile, false);
            }
        } else if (this.clock > this.sequence.size() * TICKS_PER_LIGHT + PAUSE_TICKS) {
            this.clock = -1;
        }
    }

    /** Returns true if this was the last light of the sequence. */
    boolean touch(ServerLevel level, ServerPlayer player, int tile) {
        for (int other = 0; other < this.tiles.size(); other++) {
            this.light(level, other, other == tile);
        }
        this.play(level, tile);
        if (this.sequence.get(this.repeated) == tile) {
            this.clock = -PATIENCE_TICKS;
            return ++this.repeated == this.sequence.size();
        }
        this.repeated = 0;
        this.clock = -30;
        this.light(level, tile, false);
        level.playSound(null, this.center, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 0.6F);
        player.hurtServer(level, level.damageSources().magic(), 2.0F);
        return false;
    }

    private void light(ServerLevel level, int tile, boolean lit) {
        level.setBlockAndUpdate(this.tiles.get(tile), Puzzle.tile(lit));
    }

    private void play(ServerLevel level, int tile) {
        level.playSound(null, this.tiles.get(tile), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.0F, PITCHES[tile]);
    }
}
