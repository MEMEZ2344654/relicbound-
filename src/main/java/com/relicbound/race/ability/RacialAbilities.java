package com.relicbound.race.ability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Every racial ability by name. Race files say which race has which, and when it unlocks. */
public final class RacialAbilities {
    private static final Map<String, RacialAbility> ALL = new LinkedHashMap<>();

    static {
        MortalAbilities.register(RacialAbilities::add);
        MonsterAbilities.register(RacialAbilities::add);
        OtherworldAbilities.register(RacialAbilities::add);
        ElementAbilities.register(RacialAbilities::add);
        BeastAbilities.register(RacialAbilities::add);
        Breaths.register(RacialAbilities::add);
        MortalPowers.register(RacialAbilities::add);
        BeastPowers.register(RacialAbilities::add);
        MonsterPowers.register(RacialAbilities::add);
        OtherworldPowers.register(RacialAbilities::add);
        DragonPowers.register(RacialAbilities::add);
    }

    public static final Codec<RacialAbility> CODEC = Codec.STRING.comapFlatMap(
        name -> ALL.containsKey(name) ? DataResult.success(ALL.get(name)) : DataResult.error(() -> "Unknown racial ability: " + name), RacialAbility::name);

    private RacialAbilities() {
    }

    private static void add(RacialAbility ability) {
        if (ALL.put(ability.name(), ability) != null) {
            throw new IllegalStateException("Two racial abilities are named " + ability.name());
        }
    }

    public static Collection<RacialAbility> all() {
        return Collections.unmodifiableCollection(ALL.values());
    }
}
