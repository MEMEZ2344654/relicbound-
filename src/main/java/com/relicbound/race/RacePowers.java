package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.ability.Ability;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * What a player learned from the tree of their race, and which of their abilities are on which key. It never changes; every
 * step creates a new one. Known on both sides.
 *
 * <p>Free points are worked out from the level and what was spent, so they can never get out of step.
 *
 * @param learned names of {@link RaceNode}s
 * @param slots   names of abilities, or empty strings. Empty as long as the player has not changed anything
 */
public record RacePowers(Set<String> learned, List<String> slots) {
    /** Each has a key of its own. */
    public static final int SLOTS = 5;
    public static final RacePowers NONE = new RacePowers(Set.of(), List.of());

    static final Codec<RacePowers> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.listOf().<Set<String>>xmap(Set::copyOf, List::copyOf).optionalFieldOf("learned", Set.of()).forGetter(RacePowers::learned),
        Codec.STRING.listOf(0, SLOTS).optionalFieldOf("slots", List.of()).forGetter(RacePowers::slots)
    ).apply(instance, RacePowers::new));

    public static final StreamCodec<ByteBuf, RacePowers> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public RacePowers {
        learned = Set.copyOf(learned);
        slots = List.copyOf(slots);
    }

    // --- Learning --------------------------------------------------------------------------------------------------

    public boolean knows(RaceNode node) {
        return this.learned.contains(node.name());
    }

    /** Everything the player has learned. */
    public Stream<RaceNode> known(Race race) {
        return race.tree().stream().filter(this::knows);
    }

    /** One race point per level. */
    public int free(Race race, int level) {
        return level - 1 - this.known(race).mapToInt(RaceNode::cost).sum();
    }

    /** Whether something known leads to it. */
    public boolean canReach(RaceNode node) {
        return node.requires().isEmpty() || node.requires().stream().anyMatch(this.learned::contains);
    }

    public boolean canLearn(Race race, RaceNode node, int level) {
        return !this.knows(node) && this.canReach(node) && level >= node.level() && this.free(race, level) >= node.cost();
    }

    RacePowers withLearned(Race race, RaceNode node) {
        Set<String> more = new HashSet<>(this.learned);
        more.add(node.name());
        List<String> keys = this.keys(race);
        // A new power is ready to use right away, as long as there is a key for it.
        int empty = keys.indexOf("");
        if (node.ability().isPresent() && empty >= 0) {
            keys.set(empty, node.ability().get().ability().name());
        }
        return new RacePowers(more, node.ability().isPresent() ? keys : this.slots);
    }

    // --- Abilities -------------------------------------------------------------------------------------------------

    private List<String> keys(Race race) {
        List<String> keys = new ArrayList<>(this.slots);
        if (keys.isEmpty()) {
            race.abilities().forEach(unlock -> keys.add(unlock.ability().name()));
        }
        while (keys.size() < SLOTS) {
            keys.add("");
        }
        return keys;
    }

    /** Every ability the player has: those of the race, also if they are still locked, and those they learned. */
    public List<Race.AbilityUnlock> abilities(Race race) {
        return Stream.concat(race.abilities().stream(), this.known(race).flatMap(node -> node.ability().stream())).toList();
    }

    private Race.@Nullable AbilityUnlock ability(Race race, String name) {
        return this.abilities(race).stream().filter(unlock -> unlock.ability().name().equals(name)).findFirst().orElse(null);
    }

    public boolean has(Race race, Ability ability) {
        return this.ability(race, ability.name()) != null;
    }

    /** The ability on a key, or null. */
    public Race.@Nullable AbilityUnlock onKey(Race race, int slot) {
        List<String> keys = this.keys(race);
        return slot < 0 || slot >= keys.size() || keys.get(slot).isEmpty() ? null : this.ability(race, keys.get(slot));
    }

    /** The key an ability is on, or -1. */
    public int keyOf(Race race, Ability ability) {
        return this.keys(race).indexOf(ability.name());
    }

    /** Puts an ability on a key. If it is on another one, the two trade places. */
    RacePowers withKey(Race race, String ability, int slot) {
        if (slot < 0 || slot >= SLOTS || this.ability(race, ability) == null) {
            return this;
        }
        List<String> keys = this.keys(race);
        int before = keys.indexOf(ability);
        if (before >= 0) {
            Collections.swap(keys, before, slot);
        } else {
            keys.set(slot, ability);
        }
        return new RacePowers(this.learned, keys);
    }

    /** All upgrades of an ability together. */
    public RaceNode.Upgrade upgrade(Race race, Ability ability) {
        return this.known(race).flatMap(node -> node.upgrade().stream()).filter(upgrade -> upgrade.ability().filter(ability::equals).isPresent())
            .reduce(RaceNode.Upgrade.NONE, RaceNode.Upgrade::plus);
    }
}
