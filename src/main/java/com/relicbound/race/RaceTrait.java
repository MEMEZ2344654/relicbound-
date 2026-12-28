package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.progression.PlayerProgress;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.List;
import java.util.Map;

/**
 * A passive ability or a weakness of a race. It is made only of data, so new ones need no code.
 *
 * @param stage    evolution at which it starts, from 0
 * @param level    character level at which it starts
 * @param weakness weaknesses are shown on their own, and evolving makes them milder
 * @param affixes  the same effects that gear has, by name
 * @param effects  status effects that are kept up, with their strength
 * @param immune   kinds of damage that do nothing
 * @param extra    kinds of damage that are multiplied
 * @param health   health gained every second, or lost if negative
 * @param burns    whether it sets the player on fire
 * @param stamina  additional stamina
 */
public record RaceTrait(String name, int stage, int level, boolean weakness, RaceCondition when, List<AttributeBonus> attributes, Map<String, Float> affixes,
                        Map<Holder<MobEffect>, Integer> effects, List<TagKey<DamageType>> immune, Map<TagKey<DamageType>, Float> extra, float health, boolean burns, float stamina) {
    public record AttributeBonus(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
        static final Codec<AttributeBonus> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("attribute").forGetter(AttributeBonus::attribute),
            Codec.DOUBLE.fieldOf("amount").forGetter(AttributeBonus::amount),
            AttributeModifier.Operation.CODEC.optionalFieldOf("operation", AttributeModifier.Operation.ADD_VALUE).forGetter(AttributeBonus::operation)
        ).apply(instance, AttributeBonus::new));
    }

    /** Every evolution after the one that brought it makes a passive ability this much stronger. */
    private static final float GROWTH = 0.35F;
    private static final float RELIEF = 0.25F;

    private static final Codec<TagKey<DamageType>> DAMAGE = TagKey.codec(Registries.DAMAGE_TYPE);

    static final Codec<RaceTrait> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(RaceTrait::name),
        Codec.intRange(0, 9).optionalFieldOf("stage", 0).forGetter(RaceTrait::stage),
        Codec.intRange(1, PlayerProgress.MAX_LEVEL).optionalFieldOf("level", 1).forGetter(RaceTrait::level),
        Codec.BOOL.optionalFieldOf("weakness", false).forGetter(RaceTrait::weakness),
        StringRepresentable.fromEnum(RaceCondition::values).optionalFieldOf("when", RaceCondition.ALWAYS).forGetter(RaceTrait::when),
        AttributeBonus.CODEC.listOf().optionalFieldOf("attributes", List.of()).forGetter(RaceTrait::attributes),
        Codec.unboundedMap(Codec.STRING, Codec.FLOAT).optionalFieldOf("affixes", Map.of()).forGetter(RaceTrait::affixes),
        Codec.unboundedMap(BuiltInRegistries.MOB_EFFECT.holderByNameCodec(), Codec.intRange(0, 9)).optionalFieldOf("effects", Map.of()).forGetter(RaceTrait::effects),
        DAMAGE.listOf().optionalFieldOf("immune", List.of()).forGetter(RaceTrait::immune),
        Codec.unboundedMap(DAMAGE, Codec.FLOAT).optionalFieldOf("extra_damage", Map.of()).forGetter(RaceTrait::extra),
        Codec.FLOAT.optionalFieldOf("health_per_second", 0.0F).forGetter(RaceTrait::health),
        Codec.BOOL.optionalFieldOf("burns", false).forGetter(RaceTrait::burns),
        Codec.FLOAT.optionalFieldOf("stamina", 0.0F).forGetter(RaceTrait::stamina)
    ).apply(instance, RaceTrait::new));

    public boolean isUnlocked(int currentStage, int characterLevel) {
        return currentStage >= this.stage && characterLevel >= this.level;
    }

    /** How strong it is at an evolution, before settings. */
    public float power(int currentStage) {
        int steps = Math.max(0, currentStage - this.stage);
        return this.weakness ? Math.max(0.25F, 1.0F - RELIEF * steps) : 1.0F + GROWTH * steps;
    }

    public Component displayName() {
        return Component.translatable("trait.relicbound." + this.name);
    }

    public Component description() {
        return Component.translatable("trait.relicbound." + this.name + ".description");
    }
}
