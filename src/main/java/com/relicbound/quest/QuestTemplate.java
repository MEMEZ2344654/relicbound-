package com.relicbound.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.npc.NpcProfession;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

import java.util.List;
import java.util.Optional;
import com.relicbound.progression.PlayerProgress;

/**
 * A quest as it is written in {@code data/<namespace>/quest}. Its text is {@code quest.<namespace>.<name>.title} and
 * {@code .description}.
 *
 * @param givers        who offers it
 * @param weight        how often it comes up, compared to others
 * @param story         told once per player, and offered before anything else
 * @param requires      a story quest that must be finished first
 * @param rewardPerItem emeralds on top for each thing asked for, so that bigger orders pay more
 */
public record QuestTemplate(List<NpcProfession> givers, QuestType type, String target, int minCount, int maxCount, Needs needs, int weight, boolean story,
                            Optional<Identifier> requires, float rewardPerItem, QuestRewards rewards) {
    /**
     * What a player and a village need before the quest is offered.
     *
     * @param race      only players of this race get it
     * @param raceStage how often they must have evolved
     */
    public record Needs(int minLevel, int maxLevel, int villageLevel, int reputation, Optional<Identifier> race, int raceStage) {
        static final Needs NONE = new Needs(1, 50, 1, -10, Optional.empty(), 0);

        static final Codec<Needs> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("min_level", 1).forGetter(Needs::minLevel),
            Codec.INT.optionalFieldOf("max_level", PlayerProgress.MAX_LEVEL).forGetter(Needs::maxLevel),
            Codec.INT.optionalFieldOf("village_level", 1).forGetter(Needs::villageLevel),
            Codec.INT.optionalFieldOf("reputation", -10).forGetter(Needs::reputation),
            Identifier.CODEC.optionalFieldOf("race").forGetter(Needs::race),
            Codec.INT.optionalFieldOf("race_stage", 0).forGetter(Needs::raceStage)
        ).apply(instance, Needs::new));
    }

    public static final Codec<QuestTemplate> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        NpcProfession.CODEC.listOf(1, 8).fieldOf("givers").forGetter(QuestTemplate::givers),
        QuestType.CODEC.fieldOf("type").forGetter(QuestTemplate::type),
        Codec.STRING.fieldOf("target").forGetter(QuestTemplate::target),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("min_count", 1).forGetter(QuestTemplate::minCount),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_count", 1).forGetter(QuestTemplate::maxCount),
        Needs.CODEC.optionalFieldOf("needs", Needs.NONE).forGetter(QuestTemplate::needs),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("weight", 10).forGetter(QuestTemplate::weight),
        Codec.BOOL.optionalFieldOf("story", false).forGetter(QuestTemplate::story),
        Identifier.CODEC.optionalFieldOf("requires").forGetter(QuestTemplate::requires),
        Codec.floatRange(0.0F, 64.0F).optionalFieldOf("emeralds_per_item", 0.0F).forGetter(QuestTemplate::rewardPerItem),
        QuestRewards.CODEC.fieldOf("rewards").forGetter(QuestTemplate::rewards)
    ).apply(instance, QuestTemplate::new));
}
