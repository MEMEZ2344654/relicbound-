package com.relicbound.primordial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Remembers every primordial item that was found in this world, so that none can exist twice, and none is ever lost. */
public final class PrimordialLedger extends SavedData {
    private record Entry(UUID id, PrimordialElement element, UUID owner) {
        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(Entry::id),
            PrimordialElement.CODEC.fieldOf("element").forGetter(Entry::element),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(Entry::owner)
        ).apply(instance, Entry::new));
    }

    private static final Codec<PrimordialLedger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Entry.CODEC.listOf().optionalFieldOf("found", List.of()).forGetter(ledger -> ledger.found),
        UUIDUtil.CODEC.listOf().optionalFieldOf("revoked", List.of()).forGetter(ledger -> List.copyOf(ledger.revoked)),
        Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.CODEC.listOf()).optionalFieldOf("waiting", Map.of()).forGetter(ledger -> ledger.waiting),
        Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("failed_trials", Map.of()).forGetter(ledger -> ledger.failedTrials)
    ).apply(instance, PrimordialLedger::new));
    private static final SavedDataType<PrimordialLedger> TYPE = new SavedDataType<>("relicbound_primordials",
        () -> new PrimordialLedger(List.of(), List.of(), Map.of(), Map.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final List<Entry> found;
    /** Items that were taken back by an administrator. */
    private final Set<UUID> revoked;
    /** Items on their way back to their owners. */
    private final Map<UUID, List<ItemStack>> waiting = new HashMap<>();
    /** When each player last failed which trial, in game time. */
    private final Map<String, Long> failedTrials;

    private PrimordialLedger(List<Entry> found, List<UUID> revoked, Map<UUID, List<ItemStack>> waiting, Map<String, Long> failedTrials) {
        this.found = new ArrayList<>(found);
        this.revoked = new HashSet<>(revoked);
        waiting.forEach((owner, stacks) -> this.waiting.put(owner, new ArrayList<>(stacks)));
        this.failedTrials = new HashMap<>(failedTrials);
    }

    public static PrimordialLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean has(UUID owner, PrimordialElement element) {
        return this.found.stream().anyMatch(entry -> entry.owner.equals(owner) && entry.element == element);
    }

    boolean isTaken(PrimordialElement element) {
        return this.found.stream().anyMatch(entry -> entry.element == element);
    }

    /** Writes down a new item. If the owner had one of this element before, that one is no longer real. */
    void add(PrimordialBond bond, PrimordialElement element) {
        this.found.removeIf(entry -> entry.owner.equals(bond.owner()) && entry.element == element);
        this.found.add(new Entry(bond.id(), element, bond.owner()));
        this.setDirty();
    }

    /**
     * Whether an item is the one that was written down. Items nobody knows are written down now, because the ledger may have been
     * lost, but the owner's place for that element must be free.
     */
    boolean isReal(PrimordialBond bond, PrimordialElement element) {
        if (this.revoked.contains(bond.id())) {
            return false;
        }
        for (Entry entry : this.found) {
            if (entry.owner.equals(bond.owner()) && entry.element == element) {
                return entry.id.equals(bond.id());
            }
        }
        this.add(bond, element);
        return true;
    }

    /** Forgets everything about a player. Items they still have fall to dust. */
    void reset(UUID owner) {
        this.found.stream().filter(entry -> entry.owner.equals(owner)).forEach(entry -> this.revoked.add(entry.id));
        this.found.removeIf(entry -> entry.owner.equals(owner));
        this.waiting.remove(owner);
        this.failedTrials.keySet().removeIf(key -> key.startsWith(owner.toString()));
        this.setDirty();
    }

    // --- On the way back -------------------------------------------------------------------------------------------

    void sendHome(UUID owner, ItemStack stack) {
        this.waiting.computeIfAbsent(owner, id -> new ArrayList<>()).add(stack.copy());
        this.setDirty();
    }

    /** Puts what waits for a player into free slots. Returns whether anything arrived. */
    boolean deliver(ServerPlayer player) {
        List<ItemStack> stacks = this.waiting.get(player.getUUID());
        if (stacks == null) {
            return false;
        }
        boolean arrived = stacks.removeIf(stack -> player.getInventory().getFreeSlot() >= 0 && player.getInventory().add(stack.copy()));
        if (stacks.isEmpty()) {
            this.waiting.remove(player.getUUID());
        }
        if (arrived) {
            this.setDirty();
        }
        return arrived;
    }

    // --- Trials ----------------------------------------------------------------------------------------------------

    private static String trialKey(ServerPlayer player, PrimordialElement element) {
        return player.getUUID() + "/" + element.getSerializedName();
    }

    public void failTrial(ServerPlayer player, PrimordialElement element) {
        this.failedTrials.put(trialKey(player, element), player.level().getServer().overworld().getGameTime());
        this.setDirty();
    }

    /** Ticks since the player failed a trial. Very long if they never did. */
    public long ticksSinceFailure(ServerPlayer player, PrimordialElement element) {
        Long time = this.failedTrials.get(trialKey(player, element));
        return time == null ? Long.MAX_VALUE : player.level().getServer().overworld().getGameTime() - time;
    }
}
