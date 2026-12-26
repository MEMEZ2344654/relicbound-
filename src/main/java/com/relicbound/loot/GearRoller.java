package com.relicbound.loot;

import com.relicbound.affix.Affix;
import com.relicbound.affix.AffixRoll;
import com.relicbound.affix.Affixes;
import com.relicbound.affix.AttributeAffix;
import com.relicbound.affix.Loadout;
import com.relicbound.config.ServerConfig;
import com.relicbound.item.BossWeaponItem;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.GearCategory;
import com.relicbound.rarity.Rarity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Rolls the dice: which rarity an item gets, and which affixes come with it. */
public final class GearRoller {
    /** How much one point of luck favors each step up in rarity. */
    private static final double LUCK_PER_RANK = 0.1;
    /** 10% rarity find counts as one point of luck. */
    private static final float LUCK_PER_RARITY_FIND = 10.0F;

    /** Where gear comes from, which decides the odds. */
    public enum Source {
        CRAFTED(ServerConfig.CRAFTED_WEIGHTS),
        LOOT(ServerConfig.LOOT_WEIGHTS);

        private final Map<Rarity, ForgeConfigSpec.DoubleValue> weights;

        Source(Map<Rarity, ForgeConfigSpec.DoubleValue> weights) {
            this.weights = weights;
        }
    }

    private GearRoller() {
    }

    public static boolean canRoll(ItemStack stack) {
        return GearCategory.of(stack) != null;
    }

    /** Luck from potions, gear, stats and skills. */
    public static float luck(ServerPlayer player) {
        return player.getLuck() + Loadout.of(player, player.getMainHandItem()).total(Affixes.RARITY_FIND) * LUCK_PER_RARITY_FIND;
    }

    /** Gives an item a random rarity of at least the given rank, replacing the one it had. */
    public static void roll(ItemStack stack, Source source, float luck, int minRank, RandomSource random) {
        roll(stack, pickRarity(source, luck, minRank, random), random);
    }

    /** Gives an item a certain rarity with random affixes. */
    public static void roll(ItemStack stack, Rarity rarity, RandomSource random) {
        GearCategory category = GearCategory.of(stack);
        if (category == null) {
            return;
        }
        List<Affix> picked = new ArrayList<>();
        int stats = rarity.stats();
        if (rarity == Rarity.FORTUNE) {
            picked.add(Affixes.RARITY_FIND);
            stats--;
        } else if (rarity == Rarity.CURSED) {
            // Goes first, so there is always room for it.
            pick(picked, category, 1, random, affix -> affix.type() == Affix.Type.CURSE);
        }
        pick(picked, category, stats, random, affix -> affix.type().isStat() && !undoesCurse(affix, picked));
        pick(picked, category, rarity.bonuses(), random, affix -> affix.type() == Affix.Type.BONUS);
        pick(picked, category, rarity.perks(), random, affix -> affix.type() == Affix.Type.PERK);
        pick(picked, category, rarity.effects(), random, affix -> affix.type() == Affix.Type.EFFECT);
        if (stack.getItem() instanceof BossWeaponItem weapon) {
            picked.add(Affixes.get(weapon.abilityName()));
        } else if (random.nextFloat() < rarity.abilityChance()) {
            pick(picked, category, 1, random, affix -> affix.type() == Affix.Type.ABILITY);
        }

        Gear.set(stack, rarity, picked.stream()
            .map(affix -> new AffixRoll(affix.name(), affix.hasValue() ? round(affix.valueAt(random.nextFloat(), rarity.power())) : 0.0F))
            .toList());
    }

    /** An item should not give back what its own curse takes away. */
    private static boolean undoesCurse(Affix affix, List<Affix> picked) {
        return affix instanceof AttributeAffix gained && picked.stream()
            .anyMatch(other -> other.type() == Affix.Type.CURSE && other instanceof AttributeAffix lost && lost.attribute().equals(gained.attribute()));
    }

    /** Adds up to {@code count} different affixes that fit the item. */
    private static void pick(List<Affix> picked, GearCategory category, int count, RandomSource random, Predicate<Affix> filter) {
        List<Affix> pool = new ArrayList<>(Affixes.all().stream()
            .filter(affix -> affix.fits(category) && filter.test(affix) && !picked.contains(affix)).toList());
        for (int index = 0; index < count && !pool.isEmpty(); index++) {
            picked.add(pool.remove(random.nextInt(pool.size())));
        }
    }

    public static Rarity pickRarity(Source source, float luck, int minRank, RandomSource random) {
        double total = 0.0;
        for (Rarity rarity : Rarity.values()) {
            total += weight(source, rarity, luck, minRank);
        }
        double roll = random.nextDouble() * total;
        for (Rarity rarity : Rarity.values()) {
            roll -= weight(source, rarity, luck, minRank);
            if (roll < 0.0) {
                return rarity;
            }
        }
        // Only reached if the server set every allowed chance to zero.
        return minRank > Rarity.COMMON.rank() ? Rarity.EPIC : Rarity.COMMON;
    }

    private static double weight(Source source, Rarity rarity, float luck, int minRank) {
        return rarity.rank() < minRank ? 0.0 : source.weights.get(rarity).get() * Math.max(0.1, 1.0 + luck * LUCK_PER_RANK * rarity.rank());
    }

    private static float round(float value) {
        return Math.round(value * 1000.0F) / 1000.0F;
    }
}
