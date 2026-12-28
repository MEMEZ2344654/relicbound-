package com.relicbound.soul;

import com.relicbound.network.FallenPacket;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/** What a client knows about players who are down. Does not touch any client classes, so it is safe everywhere. */
public final class ClientFallen {
    private static List<FallenPacket.Fallen> fallen = List.of();

    private ClientFallen() {
    }

    public static void receive(List<FallenPacket.Fallen> now) {
        fallen = now;
    }

    public static List<FallenPacket.Fallen> all() {
        return fallen;
    }

    public static FallenPacket.@Nullable Fallen find(UUID player) {
        for (FallenPacket.Fallen one : fallen) {
            if (one.id().equals(player)) {
                return one;
            }
        }
        return null;
    }

    static boolean isDowned(UUID player) {
        return find(player) != null;
    }

    public static void clear() {
        fallen = List.of();
    }
}
