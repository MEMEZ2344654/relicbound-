package com.relicbound.progression;

import net.minecraft.util.Util;

/**
 * What a client knows about its own player. The server sends it; nothing here is trusted by the server.
 *
 * <p>It holds plain data only, so packets can use it without touching client classes.
 */
public final class ClientProgress {
    private static PlayerProgress current = PlayerProgress.EMPTY;
    private static int recentXp;
    private static long recentXpTime;
    private static long levelUpTime;
    private static long oreSenseEnd;

    private ClientProgress() {
    }

    public static PlayerProgress get() {
        return current;
    }

    /** @param gainedXp XP just earned, or 0 if something else changed */
    public static void receive(PlayerProgress progress, int gainedXp, boolean levelUp) {
        long now = Util.getMillis();
        current = progress;
        if (gainedXp > 0) {
            // Gains that follow each other quickly are shown as one number.
            recentXp = now - recentXpTime < 1500 ? recentXp + gainedXp : gainedXp;
            recentXpTime = now;
        }
        if (levelUp) {
            levelUpTime = now;
        }
    }

    public static void clear() {
        current = PlayerProgress.EMPTY;
        recentXpTime = 0;
        levelUpTime = 0;
        oreSenseEnd = 0;
    }

    public static int recentXp() {
        return recentXp;
    }

    public static long millisSinceXp() {
        return recentXpTime == 0 ? Long.MAX_VALUE : Util.getMillis() - recentXpTime;
    }

    public static long millisSinceLevelUp() {
        return levelUpTime == 0 ? Long.MAX_VALUE : Util.getMillis() - levelUpTime;
    }

    public static void startOreSense(int ticks) {
        oreSenseEnd = Util.getMillis() + ticks * 50L;
    }

    public static boolean hasOreSense() {
        return Util.getMillis() < oreSenseEnd;
    }
}
