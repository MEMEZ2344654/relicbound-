package com.relicbound.artifact;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The artifacts that a client's own player wears, as sent by the server.
 *
 * <p>It holds plain data only, so packets can use it without touching client classes.
 */
public final class ClientArtifacts {
    private static List<ItemStack> worn = List.of();
    private static int souls;

    private ClientArtifacts() {
    }

    public static ItemStack worn(int slot) {
        return slot < worn.size() ? worn.get(slot) : ItemStack.EMPTY;
    }

    /** Souls in the Grave Lantern. */
    public static int souls() {
        return souls;
    }

    public static void receive(List<ItemStack> newWorn, int newSouls) {
        worn = List.copyOf(newWorn);
        souls = newSouls;
    }

    public static void clear() {
        worn = List.of();
        souls = 0;
    }
}
