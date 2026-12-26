package com.relicbound.npc;

import net.minecraft.util.RandomSource;

/** Makes up names for people and villages. */
public final class NpcNames {
    private static final String[] PEOPLE_START = {"Al", "Bra", "Cor", "Da", "El", "Fen", "Gar", "Hel", "Is", "Jo", "Ka", "Lor", "Mi", "Nor", "Os", "Per", "Ro", "Sil", "Tam", "Ul", "Ves", "Wil", "Yr", "Zan"};
    private static final String[] PEOPLE_END = {"a", "bert", "da", "dric", "ena", "fa", "gar", "ia", "ka", "la", "len", "lia", "mar", "mir", "na", "ner", "ra", "rek", "rin", "sa", "ta", "ton", "vik", "wen"};
    private static final String[] VILLAGE_START = {"Amber", "Ash", "Bram", "Cinder", "Clover", "Copper", "Dusk", "Elder", "Fair", "Fern", "Frost", "Gold", "Hazel", "Honey", "Iron", "Moss", "Oak", "Raven", "Reed", "Rune", "Silver", "Stone", "Thistle", "Willow"};
    private static final String[] VILLAGE_END = {"bridge", "brook", "bury", "dale", "fall", "field", "ford", "gate", "haven", "hill", "hollow", "mere", "mill", "moor", "rest", "stead", "ton", "vale", "watch", "wick"};

    private NpcNames() {
    }

    public static String person(RandomSource random) {
        return pick(PEOPLE_START, random) + pick(PEOPLE_END, random);
    }

    public static String village(RandomSource random) {
        return pick(VILLAGE_START, random) + pick(VILLAGE_END, random);
    }

    private static String pick(String[] parts, RandomSource random) {
        return parts[random.nextInt(parts.length)];
    }
}
