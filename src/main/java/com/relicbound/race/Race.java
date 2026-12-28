package com.relicbound.race;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.Relicbound;
import com.relicbound.config.ServerConfig;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.race.ability.RacialAbilities;
import com.relicbound.race.ability.RacialAbility;
import com.relicbound.rarity.Rarity;
import com.relicbound.realm.Realm;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import com.relicbound.soul.DeathGift;

/**
 * A race that players can be. Races are data: they are read from {@code data/<namespace>/relicbound/race}, and the server
 * sends them to its players. Data packs can change them or add more.
 *
 * @param order     position in the menu
 * @param unlock    what a player must have done before they can choose it, or empty if it is open to everyone
 * @param trial     what counts as this race's trial
 * @param prices    share that shops add to prices, or take off if negative
 * @param forms     the evolutions, from first to last
 * @param elements  variants to choose from. Empty for most races
 * @param elementKind what the variants are called in menus: {@code element} or {@code animal}
 * @param stamina   how much stamina players of this race start with, before levels, evolutions and stat points
 * @param tree      powers players can learn for race points, on top of {@code abilities}, which they get for free
 * @param gift      how players of this race cheat death
 */
public record Race(int order, Rarity rarity, int color, Holder<Item> icon, Optional<Requirements> unlock, RaceTrial trial, float prices, Affinity affinity,
                   List<RaceForm> forms, List<RaceTrait> traits, List<AbilityUnlock> abilities, List<RaceElement> elements,
                   String elementKind, int stamina, List<RaceNode> tree, Optional<DeathGift> gift) {
    /** Things a race gets along with. */
    public record Affinity(Optional<String> armor, Optional<String> artifact, Optional<Realm> realm) {
        static final Affinity NONE = new Affinity(Optional.empty(), Optional.empty(), Optional.empty());

        static final Codec<Affinity> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("armor").forGetter(Affinity::armor),
            Codec.STRING.optionalFieldOf("artifact").forGetter(Affinity::artifact),
            StringRepresentable.fromEnum(Realm::values).optionalFieldOf("realm").forGetter(Affinity::realm)
        ).apply(instance, Affinity::new));
    }

    /** An active ability with the evolution and character level it needs, and the stamina it costs. */
    public record AbilityUnlock(RacialAbility ability, int stage, int level, int stamina) {
        static final Codec<AbilityUnlock> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RacialAbilities.CODEC.fieldOf("name").forGetter(AbilityUnlock::ability),
            Codec.intRange(0, 9).optionalFieldOf("stage", 0).forGetter(AbilityUnlock::stage),
            Codec.intRange(1, PlayerProgress.MAX_LEVEL).optionalFieldOf("level", 1).forGetter(AbilityUnlock::level),
            Codec.intRange(0, 1000).optionalFieldOf("stamina", 0).forGetter(AbilityUnlock::stamina)
        ).apply(instance, AbilityUnlock::new));

        /** The stamina it costs after settings and upgrades. */
        public int cost(RaceNode.Upgrade upgrade) {
            return (int) Math.round(this.stamina * (1.0 - upgrade.stamina()) * ServerConfig.STAMINA_COST.get());
        }

        public boolean isUnlocked(int currentStage, int characterLevel) {
            return currentStage >= this.stage && characterLevel >= this.level;
        }
    }

    /** How many abilities a race can have from the start. More can be learned, see {@link RaceNode}. */
    public static final int MAX_ABILITIES = 3;

    public static final ResourceKey<Registry<Race>> REGISTRY = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "race"));

    public static final Codec<Race> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.optionalFieldOf("order", 1000).forGetter(Race::order),
        Rarity.CODEC.fieldOf("rarity").forGetter(Race::rarity),
        Codec.INT.fieldOf("color").forGetter(Race::color),
        Item.CODEC.fieldOf("icon").forGetter(Race::icon),
        Requirements.CODEC.optionalFieldOf("unlock").forGetter(Race::unlock),
        StringRepresentable.fromEnum(RaceTrial::values).optionalFieldOf("trial", RaceTrial.ANY_KILL).forGetter(Race::trial),
        Codec.floatRange(-0.5F, 0.5F).optionalFieldOf("shop_prices", 0.0F).forGetter(Race::prices),
        Affinity.CODEC.optionalFieldOf("affinity", Affinity.NONE).forGetter(Race::affinity),
        RaceForm.CODEC.listOf(1, 10).fieldOf("forms").forGetter(Race::forms),
        RaceTrait.CODEC.listOf().optionalFieldOf("traits", List.of()).forGetter(Race::traits),
        AbilityUnlock.CODEC.listOf(0, MAX_ABILITIES).optionalFieldOf("abilities", List.of()).forGetter(Race::abilities),
        RaceElement.CODEC.listOf().optionalFieldOf("elements", List.of()).forGetter(Race::elements),
        Codec.STRING.optionalFieldOf("element_kind", "element").forGetter(Race::elementKind),
        Codec.intRange(1, 1000).optionalFieldOf("stamina", 100).forGetter(Race::stamina),
        RaceNode.CODEC.listOf().optionalFieldOf("tree", List.of()).forGetter(Race::tree),
        DeathGift.CODEC.optionalFieldOf("death_gift").forGetter(Race::gift)
    ).apply(instance, Race::new));

    public @Nullable RaceElement element(String name) {
        return this.elements.stream().filter(element -> element.name().equals(name)).findFirst().orElse(null);
    }

    /** This race with everything a variant adds. */
    Race with(RaceElement element) {
        List<RaceForm> newForms = this.forms.stream().map(form -> form.withMore(element.stats(), element.looks())).toList();
        return new Race(this.order, this.rarity, element.color(), element.icon(), this.unlock, this.trial, this.prices, this.affinity, newForms,
            Stream.concat(this.traits.stream(), element.traits().stream()).toList(),
            Stream.concat(this.abilities.stream(), element.abilities().stream()).limit(MAX_ABILITIES).toList(), this.elements, this.elementKind, this.stamina,
            Stream.concat(this.tree.stream(), element.tree().stream()).toList(), this.gift);
    }

    public RaceForm form(int stage) {
        return this.forms.get(Math.clamp(stage, 0, this.forms.size() - 1));
    }

    public int lastStage() {
        return this.forms.size() - 1;
    }

    // --- Text ------------------------------------------------------------------------------------------------------

    private static String key(Identifier id) {
        return "race." + id.getNamespace() + "." + id.getPath();
    }

    public static MutableComponent name(Identifier id) {
        return Component.translatable(key(id));
    }

    /** @param part {@code description}, {@code strengths} or {@code weaknesses} */
    public static MutableComponent text(Identifier id, String part) {
        return Component.translatable(key(id) + "." + part);
    }

    public MutableComponent formName(Identifier id, int stage) {
        return Component.translatable(key(id) + ".form." + this.form(stage).name());
    }
}
