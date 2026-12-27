package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.progression.PlayerStat;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * One step of a race's evolution. The first is what everyone starts as.
 *
 * @param stats        racial stat points in this form. They are on top of the points players spend, and can be negative
 * @param looks        parts that everyone can see on the player, such as {@code horns} or {@code tail}
 * @param skin         name of a texture that is laid over the player's skin
 * @param size         how big the player is, compared to everyone else
 * @param flight       how many seconds their wings carry them. 0 for those who cannot fly
 * @param requirements what it takes to get here from the form before
 */
public record RaceForm(String name, Map<PlayerStat, Integer> stats, List<String> looks, Optional<String> skin, float size, float flight, Requirements requirements) {
    static final Codec<RaceForm> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(RaceForm::name),
        Codec.unboundedMap(PlayerStat.CODEC, Codec.intRange(-50, 50)).optionalFieldOf("stats", Map.of()).forGetter(RaceForm::stats),
        Codec.STRING.listOf().optionalFieldOf("looks", List.of()).forGetter(RaceForm::looks),
        Codec.STRING.optionalFieldOf("skin").forGetter(RaceForm::skin),
        Codec.floatRange(0.6F, 1.1F).optionalFieldOf("size", 1.0F).forGetter(RaceForm::size),
        Codec.floatRange(0.0F, 3600.0F).optionalFieldOf("flight", 0.0F).forGetter(RaceForm::flight),
        Requirements.CODEC.optionalFieldOf("requirements", Requirements.NONE).forGetter(RaceForm::requirements)
    ).apply(instance, RaceForm::new));

    /** This form with more stat points and parts. */
    RaceForm withMore(Map<PlayerStat, Integer> more, List<String> moreLooks) {
        Map<PlayerStat, Integer> sum = new EnumMap<>(PlayerStat.class);
        sum.putAll(this.stats);
        more.forEach((stat, points) -> sum.merge(stat, points, Integer::sum));
        return new RaceForm(this.name, Map.copyOf(sum), Stream.concat(this.looks.stream(), moreLooks.stream()).toList(), this.skin, this.size, this.flight, this.requirements);
    }

    public int stat(PlayerStat stat) {
        return this.stats.getOrDefault(stat, 0);
    }
}
