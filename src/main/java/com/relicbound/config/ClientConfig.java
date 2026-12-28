package com.relicbound.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Display settings each player chooses for themselves, stored in {@code config/relicbound-client.toml}. */
public final class ClientConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue DROP_BEAMS = BUILDER
        .comment("Whether dropped items of Rare rarity and above shine in their color.")
        .define("rarity.dropBeams", true);

    public static final ForgeConfigSpec.BooleanValue DROP_SOUND = BUILDER
        .comment("Whether a chime plays when Legendary, Mythic, Cursed, Fortune or Gold gear drops nearby.")
        .define("rarity.dropSound", true);

    public static final ForgeConfigSpec.BooleanValue SLOT_MARKERS = BUILDER
        .comment("Whether gear shows its rarity color in the corner of its slot.")
        .define("rarity.slotMarkers", true);

    public static final ForgeConfigSpec.BooleanValue LEVEL_BAR = BUILDER
        .comment("Whether your level and progression XP are shown next to the hotbar.")
        .define("progression.levelBar", true);

    public static final ForgeConfigSpec.BooleanValue DUNGEON_INFO = BUILDER
        .comment("Whether lives, seals and the current goal are shown inside dungeons.")
        .define("dungeons.showInfo", true);

    public static final ForgeConfigSpec.BooleanValue QUEST_TRACKER = BUILDER
        .comment("Whether the tracked quest is shown at the edge of the screen.")
        .define("quests.showTracker", true);

    public static final ForgeConfigSpec.BooleanValue OTHER_QUESTS = BUILDER
        .comment("Whether all other active quests are listed below the tracked one.")
        .define("quests.showOthers", true);

    public static final ForgeConfigSpec.BooleanValue RACE_LOOKS = BUILDER
        .comment("Whether players look like their race, with horns, wings, ears, tails and so on.")
        .define("races.showLooks", true);

    public static final ForgeConfigSpec.BooleanValue RACE_SKIN_COLORS = BUILDER
        .comment("Whether races also change the color of a player's skin.")
        .define("races.skinColors", false);

    public static final ForgeConfigSpec.BooleanValue PRIMORDIAL_PARTICLES = BUILDER
        .comment("Whether particles come off primordial items in hands and on the ground.")
        .define("primordials.showParticles", true);

    public static final ForgeConfigSpec.BooleanValue RACE_AURAS = BUILDER
        .comment("Whether players in the last form of their race are surrounded by particles.")
        .define("races.showAuras", true);

    /** Must stay below every setting: building the spec closes the list. */
    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ClientConfig() {
    }
}
