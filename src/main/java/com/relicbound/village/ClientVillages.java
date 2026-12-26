package com.relicbound.village;

import org.jspecify.annotations.Nullable;

import java.util.List;

/** Passes the list of known villages on to the journal. Holds no client-only classes, so packets can use it. */
public final class ClientVillages {
    private static @Nullable List<VillageInfo> waiting;

    private ClientVillages() {
    }

    public static void receive(List<VillageInfo> villages) {
        waiting = villages;
    }

    /** What arrived since the last call, or null. */
    public static @Nullable List<VillageInfo> take() {
        List<VillageInfo> villages = waiting;
        waiting = null;
        return villages;
    }
}
