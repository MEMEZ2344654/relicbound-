package com.relicbound.dungeon;

import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

/**
 * What a client knows about dungeons. The server sends it; nothing here is trusted by the server.
 *
 * <p>It holds plain data only, so packets can use it without touching client classes.
 */
public final class ClientDungeon {
    /**
     * A gate the server wants to show.
     *
     * @param open    the dungeon that is open behind it, or null
     * @param players how many are inside
     */
    public record Gate(BlockPos pos, @Nullable DungeonStatus open, int players) {
    }

    private static @Nullable DungeonStatus status;
    private static @Nullable Gate gate;

    private ClientDungeon() {
    }

    /** The dungeon the player is in, or null. */
    public static @Nullable DungeonStatus status() {
        return status;
    }

    public static void receive(@Nullable DungeonStatus newStatus) {
        status = newStatus;
    }

    public static void showGate(Gate newGate) {
        gate = newGate;
    }

    /** Returns a gate that should be shown now, once. */
    public static @Nullable Gate takeGate() {
        Gate shown = gate;
        gate = null;
        return shown;
    }

    public static void clear() {
        status = null;
        gate = null;
    }
}
