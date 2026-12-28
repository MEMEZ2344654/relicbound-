package com.relicbound.armor;

import java.util.List;

/**
 * An 8x8 one-color picture stored in a single {@code long}. Bit {@code y * 8 + x} is the pixel at column x, row y,
 * counted from the top left.
 */
public final class Emblem {
    public static final int SIZE = 8;
    public static final long EMPTY = 0L;

    public static final long RUNE = of("...##...", "..####..", ".##..##.", "##.##.##", "##.##.##", ".##..##.", "..####..", "...##...");
    public static final long FLAME = of("...#....", "...##...", "..###.#.", ".####.#.", ".######.", "###..##.", "##...##.", ".##.##..");
    public static final long WAVE = of("..###...", ".#####..", "###..##.", "##....#.", "##......", "###...##", ".######.", "..####..");
    public static final long BOLT = of("....###.", "...###..", "..###...", ".######.", "...###..", "..###...", ".##.....", ".#......");
    public static final long EYE = of("........", "..####..", ".#....#.", "#..##..#", "#..##..#", ".#....#.", "..####..", "........");
    public static final long SWORD = of("......##", ".....###", "....###.", "#..###..", "##.##...", ".###....", ".####...", "#..##...");
    public static final long SKULL = of(".######.", "########", "#..##..#", "#..##..#", "########", ".##..##.", "..####..", "..#..#..");
    public static final long CROWN = of("........", "#..##..#", "#..##..#", "##.##.##", "########", "########", ".######.", "........");
    public static final long HEART = of("........", ".##..##.", "########", "########", ".######.", "..####..", "...##...", "........");
    public static final long STAR = of("...##...", "...##...", "########", ".######.", "..####..", ".######.", ".##..##.", "##....##");
    public static final long CROSS = of("...##...", "...##...", "...##...", "########", "########", "...##...", "...##...", "...##...");

    public static final long LEAF = of("......##", "...####.", "..#####.", ".######.", ".#####..", ".####...", ".#......", "#.......");
    public static final long WING = of("#.......", "##...#..", "###..##.", "####.###", ".#######", "..######", "...####.", ".....##.");

    /** The ready-made emblems offered by the armor bench. The first one clears the drawing. */
    public static final List<Long> PRESETS =
        List.of(EMPTY, RUNE, FLAME, WAVE, BOLT, EYE, SWORD, SKULL, CROWN, HEART, STAR, CROSS, LEAF, WING);

    private Emblem() {
    }

    public static boolean isSet(long emblem, int x, int y) {
        return (emblem >>> (y * SIZE + x) & 1L) != 0;
    }

    public static long with(long emblem, int x, int y, boolean set) {
        long bit = 1L << (y * SIZE + x);
        return set ? emblem | bit : emblem & ~bit;
    }

    private static long of(String... rows) {
        long emblem = EMPTY;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                emblem = with(emblem, x, y, rows[y].charAt(x) == '#');
            }
        }
        return emblem;
    }
}
