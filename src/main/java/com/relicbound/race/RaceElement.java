package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.progression.PlayerStat;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A variant of a race, such as fire for dragonborn. Players of such a race choose one of them, once.
 *
 * @param stats     racial stat points on top of those of every form
 * @param looks     parts that everyone can see, on top of those of every form
 * @param fur       texture of the animal parts, or empty if it has none
 * @param traits    passive abilities and weaknesses on top of those all variants share
 * @param abilities active abilities on top of those all variants share
 * @param tree      powers to learn on top of those all variants share
 */
public record RaceElement(String name, int color, Holder<Item> icon, Map<PlayerStat, Integer> stats, List<String> looks, Optional<String> fur, List<RaceTrait> traits, List<Race.AbilityUnlock> abilities,
                          List<RaceNode> tree) {
    static final Codec<RaceElement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(RaceElement::name),
        Codec.INT.fieldOf("color").forGetter(RaceElement::color),
        Item.CODEC.fieldOf("icon").forGetter(RaceElement::icon),
        Codec.unboundedMap(PlayerStat.CODEC, Codec.intRange(-50, 50)).optionalFieldOf("stats", Map.of()).forGetter(RaceElement::stats),
        Codec.STRING.listOf().optionalFieldOf("looks", List.of()).forGetter(RaceElement::looks),
        Codec.STRING.optionalFieldOf("fur").forGetter(RaceElement::fur),
        RaceTrait.CODEC.listOf().optionalFieldOf("traits", List.of()).forGetter(RaceElement::traits),
        Race.AbilityUnlock.CODEC.listOf(0, Race.MAX_ABILITIES).optionalFieldOf("abilities", List.of()).forGetter(RaceElement::abilities),
        RaceNode.CODEC.listOf().optionalFieldOf("tree", List.of()).forGetter(RaceElement::tree)
    ).apply(instance, RaceElement::new));

    /** Such as "Fire". */
    public MutableComponent displayName() {
        return Component.translatable("element.relicbound." + this.name);
    }
}
