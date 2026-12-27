package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What a player's race data consists of.
 *
 * @param race     empty until the player has chosen
 * @param element  the variant of the race, or empty
 * @param stage    index of the current evolution
 * @param trial    progress in the trial for the next evolution
 * @param unlocked races an administrator has opened for this player
 * @param powers   what they learned from the tree of their race, and which keys it is on
 */
public record PlayerRace(Optional<Identifier> race, String element, int stage, int trial, Set<Identifier> unlocked, RacePowers powers) {
    static final PlayerRace NONE = new PlayerRace(Optional.empty(), "", 0, 0, Set.of(), RacePowers.NONE);

    static final Codec<PlayerRace> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Identifier.CODEC.optionalFieldOf("race").forGetter(PlayerRace::race),
        Codec.STRING.optionalFieldOf("element", "").forGetter(PlayerRace::element),
        Codec.intRange(0, 9).optionalFieldOf("stage", 0).forGetter(PlayerRace::stage),
        Codec.INT.optionalFieldOf("trial", 0).forGetter(PlayerRace::trial),
        Identifier.CODEC.listOf().<Set<Identifier>>xmap(Set::copyOf, List::copyOf).optionalFieldOf("unlocked", Set.of()).forGetter(PlayerRace::unlocked),
        RacePowers.CODEC.optionalFieldOf("powers", RacePowers.NONE).forGetter(PlayerRace::powers)
    ).apply(instance, PlayerRace::new));

    PlayerRace withRace(Identifier id, String newElement) {
        return new PlayerRace(Optional.of(id), newElement, 0, 0, this.unlocked, RacePowers.NONE);
    }

    /** Keeps the evolution, but every variant has powers of its own to learn. */
    PlayerRace withElement(String newElement) {
        return new PlayerRace(this.race, newElement, this.stage, this.trial, this.unlocked, RacePowers.NONE);
    }

    PlayerRace withoutRace() {
        return new PlayerRace(Optional.empty(), "", 0, 0, this.unlocked, RacePowers.NONE);
    }

    PlayerRace withStage(int newStage) {
        return new PlayerRace(this.race, this.element, newStage, 0, this.unlocked, this.powers);
    }

    PlayerRace withTrial(int newTrial) {
        return new PlayerRace(this.race, this.element, this.stage, newTrial, this.unlocked, this.powers);
    }

    PlayerRace withUnlocked(Identifier id) {
        Set<Identifier> more = new HashSet<>(this.unlocked);
        more.add(id);
        return new PlayerRace(this.race, this.element, this.stage, this.trial, Set.copyOf(more), this.powers);
    }

    PlayerRace withPowers(RacePowers newPowers) {
        return new PlayerRace(this.race, this.element, this.stage, this.trial, this.unlocked, newPowers);
    }
}
