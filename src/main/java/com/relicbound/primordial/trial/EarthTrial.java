package com.relicbound.primordial.trial;

import com.relicbound.block.ResonantStoneBlock;
import com.relicbound.entity.ModEntities;
import com.relicbound.primordial.PrimordialElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The mountain hums a song that grows with every verse. Between the verses its guards come. One wrong note ends it. */
final class EarthTrial extends Trial {
    static final int STONE_DISTANCE = 6;
    private static final int FIRST_VERSE = 4;
    private static final int LAST_VERSE = 8;
    private static final int TICKS_PER_NOTE = 14;
    private static final int LIT_TICKS = 9;
    private static final int ANSWER_TICKS = 500;
    private static final double REACH = 14.0;

    private enum Phase {
        LISTEN,
        ANSWER,
        FIGHT
    }

    private final List<Integer> song = new ArrayList<>();
    private Phase phase = Phase.LISTEN;
    private int clock = -40;
    private int answered;
    private boolean wrong;

    EarthTrial(ServerPlayer player, BlockPos center) {
        super(player, PrimordialElement.EARTH, center);
        for (int note = 0; note < FIRST_VERSE; note++) {
            this.addNote();
        }
    }

    private void addNote() {
        this.song.add(this.level.getRandom().nextInt(ResonantStoneBlock.NOTES));
    }

    /** Whether the four stones still stand around the altar. */
    static boolean isWhole(ServerPlayer player, BlockPos center) {
        for (int note = 0; note < ResonantStoneBlock.NOTES; note++) {
            if (!(player.level().getBlockState(stone(center, note)).getBlock() instanceof ResonantStoneBlock)) {
                return false;
            }
        }
        return true;
    }

    static BlockPos stone(BlockPos center, int note) {
        return switch (note) {
            case 0 -> center.north(STONE_DISTANCE);
            case 1 -> center.east(STONE_DISTANCE);
            case 2 -> center.south(STONE_DISTANCE);
            default -> center.west(STONE_DISTANCE);
        };
    }

    List<Integer> song() {
        return List.copyOf(this.song);
    }

    boolean isAnswering() {
        return this.phase == Phase.ANSWER;
    }

    @Override
    Result run() {
        if (this.wrong || !isWhole(this.player, this.center) || !this.player.blockPosition().closerThan(this.center, REACH)) {
            return Result.FAILED;
        }
        this.clock++;
        switch (this.phase) {
            case LISTEN -> this.sing();
            case ANSWER -> {
                this.show(this.step("answer", this.answered, this.song.size()), 1.0 - (double) this.clock / ANSWER_TICKS);
                if (this.clock > ANSWER_TICKS) {
                    return Result.FAILED;
                }
                if (this.answered == this.song.size()) {
                    if (this.song.size() == LAST_VERSE) {
                        return Result.WON;
                    }
                    this.callGuards();
                }
            }
            case FIGHT -> {
                this.show(this.step("fight"), this.mobs.size() / 4.0);
                this.hunt();
                if (this.mobs.isEmpty()) {
                    this.addNote();
                    this.answered = 0;
                    this.phase = Phase.LISTEN;
                    this.clock = -50;
                }
            }
        }
        return Result.RUNNING;
    }

    private void sing() {
        this.show(this.step("listen", this.song.size() - FIRST_VERSE + 1, LAST_VERSE - FIRST_VERSE + 1), (double) Math.max(0, this.clock) / (this.song.size() * TICKS_PER_NOTE));
        if (this.clock < 0) {
            return;
        }
        int index = this.clock / TICKS_PER_NOTE;
        int within = this.clock % TICKS_PER_NOTE;
        if (index >= this.song.size()) {
            this.phase = Phase.ANSWER;
            this.clock = 0;
        } else if (within == 0) {
            this.ring(this.song.get(index), true);
        } else if (within == LIT_TICKS) {
            this.light(this.song.get(index), false);
        }
    }

    private void ring(int note, boolean lit) {
        this.light(note, lit);
        BlockPos stone = stone(this.center, note);
        ResonantStoneBlock.play(this.level, stone, note);
        this.motes(Vec3.atCenterOf(stone).add(0.0, 0.9, 0.0), 12, 0.25);
    }

    private void light(int note, boolean lit) {
        BlockPos stone = stone(this.center, note);
        BlockState state = this.level.getBlockState(stone);
        if (state.getBlock() instanceof ResonantStoneBlock) {
            this.level.setBlockAndUpdate(stone, state.setValue(ResonantStoneBlock.LIT, lit));
        }
    }

    private void callGuards() {
        this.phase = Phase.FIGHT;
        this.clock = 0;
        int guards = Math.min(4, 1 + this.song.size() - FIRST_VERSE + 1);
        for (int guard = 0; guard < guards; guard++) {
            double angle = Math.PI * 2.0 * guard / guards + 0.785;
            this.summon(guard == 0 ? ModEntities.FORGE_SENTINEL.get() : ModEntities.CRYPTBOUND.get(),
                BlockPos.containing(this.center.getX() + 0.5 + Math.cos(angle) * 6.0, this.center.getY(), this.center.getZ() + 0.5 + Math.sin(angle) * 6.0), 1.0F);
        }
        this.sound(SoundEvents.WARDEN_EMERGE, 1.0F, 1.4F);
    }

    /** A player struck one of the stones. */
    void touch(BlockPos pos) {
        if (this.phase != Phase.ANSWER || this.answered >= this.song.size()) {
            return;
        }
        for (int note = 0; note < ResonantStoneBlock.NOTES; note++) {
            this.light(note, false);
            if (stone(this.center, note).equals(pos)) {
                this.ring(note, true);
                if (this.song.get(this.answered) == note) {
                    this.answered++;
                } else {
                    this.wrong = true;
                }
            }
        }
    }

    @Override
    void end() {
        super.end();
        for (int note = 0; note < ResonantStoneBlock.NOTES; note++) {
            this.light(note, false);
        }
    }
}
