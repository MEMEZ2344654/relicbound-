package com.relicbound.mastery;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;

import java.util.EnumMap;
import java.util.Map;

/**
 * How far a player has come with one kind of weapon. It never changes; every step creates a new one.
 *
 * @param xp      since the last level
 * @param kills   enemies defeated with it
 * @param bosses  of those, bosses
 * @param combos  special fourth strikes
 * @param endings enemies finished off
 */
public record Mastery(int level, int xp, int kills, int bosses, int combos, int endings) {
    public static final int MAX_LEVEL = 50;
    public static final Mastery NEW = new Mastery(0, 0, 0, 0, 0, 0);

    /** What a player can do with a weapon, and the level it takes. */
    public enum Reward {
        /** Every fourth full strike. */
        COMBO(10),
        PASSIVE_1(15),
        /** Has a key of its own. */
        TECHNIQUE(20),
        PASSIVE_2(30),
        /** A full strike while sneaking. */
        SNEAK(35),
        /** Ends the fight for weak enemies. */
        FINISHER(40),
        /** The key of the technique while sneaking. */
        LEGEND(50);

        private final int level;

        Reward(int level) {
            this.level = level;
        }

        public int level() {
            return this.level;
        }
    }

    /** Things to do with a weapon. Each has three steps. */
    public enum Challenge {
        KILLS(50, 250, 1000),
        BOSSES(1, 5, 15),
        COMBOS(25, 150, 500),
        ENDINGS(10, 50, 200);

        private static final int[] XP = {250, 900, 3000};
        private final int[] steps;

        Challenge(int... steps) {
            this.steps = steps;
        }

        public int steps() {
            return this.steps.length;
        }

        public int needed(int step) {
            return this.steps[Math.min(step, this.steps.length - 1)];
        }

        /** How many steps are done with this count. */
        public int done(int count) {
            int done = 0;
            while (done < this.steps.length && count >= this.steps[done]) {
                done++;
            }
            return done;
        }

        static int xp(int step) {
            return XP[step];
        }
    }

    static final Codec<Mastery> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.optionalFieldOf("level", 0).forGetter(Mastery::level),
        Codec.INT.optionalFieldOf("xp", 0).forGetter(Mastery::xp),
        Codec.INT.optionalFieldOf("kills", 0).forGetter(Mastery::kills),
        Codec.INT.optionalFieldOf("bosses", 0).forGetter(Mastery::bosses),
        Codec.INT.optionalFieldOf("combos", 0).forGetter(Mastery::combos),
        Codec.INT.optionalFieldOf("endings", 0).forGetter(Mastery::endings)
    ).apply(instance, Mastery::new));

    public static final Codec<Map<WeaponType, Mastery>> MAP_CODEC = Codec.unboundedMap(WeaponType.CODEC, CODEC).xmap(map -> {
        Map<WeaponType, Mastery> copy = new EnumMap<>(WeaponType.class);
        copy.putAll(map);
        return copy;
    }, map -> map);

    public static int xpForNext(int level) {
        return (int) Math.round(60.0 + 12.0 * Math.pow(level, 1.4));
    }

    public boolean isMaxLevel() {
        return this.level >= MAX_LEVEL;
    }

    public boolean has(Reward reward) {
        return this.level >= reward.level;
    }

    public int count(Challenge challenge) {
        return switch (challenge) {
            case KILLS -> this.kills;
            case BOSSES -> this.bosses;
            case COMBOS -> this.combos;
            case ENDINGS -> this.endings;
        };
    }

    // --- What every level gives ------------------------------------------------------------------------------------

    public float damageBonus() {
        return this.level * 0.006F;
    }

    public float speedBonus() {
        return this.level * 0.003F;
    }

    public float critChance() {
        return this.level * 0.0015F;
    }

    // --- Changes ---------------------------------------------------------------------------------------------------

    Mastery withXp(int amount) {
        int newLevel = this.level;
        int newXp = this.xp + amount;
        while (newLevel < MAX_LEVEL && newXp >= xpForNext(newLevel)) {
            newXp -= xpForNext(newLevel);
            newLevel++;
        }
        return new Mastery(newLevel, newLevel >= MAX_LEVEL ? 0 : newXp, this.kills, this.bosses, this.combos, this.endings);
    }

    Mastery withLevel(int newLevel) {
        return new Mastery(Mth.clamp(newLevel, 0, MAX_LEVEL), 0, this.kills, this.bosses, this.combos, this.endings);
    }

    Mastery with(Challenge challenge, int more) {
        return new Mastery(this.level, this.xp, this.kills + (challenge == Challenge.KILLS ? more : 0), this.bosses + (challenge == Challenge.BOSSES ? more : 0),
            this.combos + (challenge == Challenge.COMBOS ? more : 0), this.endings + (challenge == Challenge.ENDINGS ? more : 0));
    }
}
