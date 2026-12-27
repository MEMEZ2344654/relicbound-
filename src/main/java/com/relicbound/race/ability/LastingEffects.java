package com.relicbound.race.ability;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** Things that go on for a while after an ability was used. They end early when the player dies or leaves. */
public final class LastingEffects {
    private record Lasting(String name, ServerPlayer owner, int start, int end, int interval, Consumer<ServerPlayer> action) {
    }

    private static final Map<UUID, List<Lasting>> RUNNING = new HashMap<>();

    private LastingEffects() {
    }

    /** @param interval ticks between two runs. The first run comes after one interval */
    public static void start(ServerPlayer player, String name, int ticks, int interval, Consumer<ServerPlayer> action) {
        List<Lasting> list = RUNNING.computeIfAbsent(player.getUUID(), id -> new ArrayList<>());
        list.removeIf(lasting -> lasting.name.equals(name));
        list.add(new Lasting(name, player, player.tickCount, player.tickCount + ticks, interval, action));
    }

    public static boolean isRunning(ServerPlayer player, String name) {
        return RUNNING.getOrDefault(player.getUUID(), List.of()).stream().anyMatch(lasting -> lasting.owner == player && lasting.name.equals(name) && player.tickCount <= lasting.end);
    }

    public static void stop(ServerPlayer player, String name) {
        RUNNING.getOrDefault(player.getUUID(), new ArrayList<>()).removeIf(lasting -> lasting.name.equals(name));
    }

    public static void tick(ServerPlayer player) {
        List<Lasting> list = RUNNING.get(player.getUUID());
        if (list == null) {
            return;
        }
        list.removeIf(lasting -> lasting.owner != player || player.tickCount > lasting.end || !player.isAlive());
        if (list.isEmpty()) {
            RUNNING.remove(player.getUUID());
            return;
        }
        // An action may start or stop something itself.
        for (Lasting lasting : List.copyOf(list)) {
            int ticks = player.tickCount - lasting.start;
            if (ticks > 0 && ticks % lasting.interval == 0) {
                lasting.action.accept(player);
            }
        }
    }

    public static void unload(ServerPlayer player) {
        RUNNING.remove(player.getUUID());
    }
}
