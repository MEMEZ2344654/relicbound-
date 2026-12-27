package com.relicbound.primordial;

import java.util.List;

/** The elements the player has found, for the journal. Holds no client-only classes, so packets can use it. */
public final class ClientPrimordials {
    private static List<PrimordialElement> found = List.of();

    private ClientPrimordials() {
    }

    public static void receive(List<PrimordialElement> elements) {
        found = List.copyOf(elements);
    }

    public static boolean hasFound(PrimordialElement element) {
        return found.contains(element);
    }

    public static void clear() {
        found = List.of();
    }
}
