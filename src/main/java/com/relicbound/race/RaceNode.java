package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.race.ability.RacialAbilities;
import com.relicbound.race.ability.RacialAbility;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Optional;

/**
 * Something players of a race can learn for race points. It brings a new ability, a passive ability, or an upgrade.
 *
 * @param name     unique within the race
 * @param column   position in the tree, from 0 to 2
 * @param row      position in the tree, from 0 at the top
 * @param level    character level it needs
 * @param cost     price in race points
 * @param requires names of what leads here. Knowing one of them is enough. Empty for the first one
 * @param icon     shown in the tree for passive abilities
 */
public record RaceNode(String name, int column, int row, int level, int cost, List<String> requires, Optional<Holder<Item>> icon,
                       Optional<Race.AbilityUnlock> ability, Optional<RaceTrait> trait, Optional<Upgrade> upgrade) {
    /**
     * Makes one ability better.
     *
     * @param power    added to how strong it is
     * @param cooldown share taken off its cooldown
     * @param stamina  share taken off what it costs
     */
    public record Upgrade(Optional<RacialAbility> ability, int power, float cooldown, float stamina) {
        public static final Upgrade NONE = new Upgrade(Optional.empty(), 0, 0.0F, 0.0F);

        static final Codec<Upgrade> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RacialAbilities.CODEC.optionalFieldOf("ability").forGetter(Upgrade::ability),
            Codec.intRange(0, 20).optionalFieldOf("power", 0).forGetter(Upgrade::power),
            Codec.floatRange(0.0F, 0.5F).optionalFieldOf("cooldown", 0.0F).forGetter(Upgrade::cooldown),
            Codec.floatRange(0.0F, 0.9F).optionalFieldOf("stamina", 0.0F).forGetter(Upgrade::stamina)
        ).apply(instance, Upgrade::new));

        Upgrade plus(Upgrade other) {
            return new Upgrade(this.ability, this.power + other.power, this.cooldown + other.cooldown, Math.min(0.9F, this.stamina + other.stamina));
        }
    }

    public static final int COLUMNS = 3;

    static final Codec<RaceNode> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(RaceNode::name),
        Codec.intRange(0, COLUMNS - 1).fieldOf("column").forGetter(RaceNode::column),
        Codec.intRange(0, 30).fieldOf("row").forGetter(RaceNode::row),
        Codec.intRange(1, PlayerProgress.MAX_LEVEL).optionalFieldOf("level", 1).forGetter(RaceNode::level),
        Codec.intRange(0, 1000).optionalFieldOf("cost", 1).forGetter(RaceNode::cost),
        Codec.STRING.listOf().optionalFieldOf("requires", List.of()).forGetter(RaceNode::requires),
        Item.CODEC.optionalFieldOf("icon").forGetter(RaceNode::icon),
        Race.AbilityUnlock.CODEC.optionalFieldOf("ability").forGetter(RaceNode::ability),
        RaceTrait.CODEC.optionalFieldOf("trait").forGetter(RaceNode::trait),
        Upgrade.CODEC.optionalFieldOf("upgrade").forGetter(RaceNode::upgrade)
    ).apply(instance, RaceNode::new));
}
