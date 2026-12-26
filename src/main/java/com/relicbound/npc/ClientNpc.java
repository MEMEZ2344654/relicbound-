package com.relicbound.npc;

import org.jspecify.annotations.Nullable;

/** Passes conversations on to the screen. Holds no client-only classes, so packets can use it. */
public final class ClientNpc {
    private static @Nullable NpcView waiting;

    private ClientNpc() {
    }

    public static void receive(NpcView view) {
        waiting = view;
    }

    /** What arrived since the last call, or null. */
    public static @Nullable NpcView take() {
        NpcView view = waiting;
        waiting = null;
        return view;
    }
}
