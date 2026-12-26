package com.relicbound.config;

import com.relicbound.rarity.Rarity;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/** Gameplay settings chosen by the server and sent to its players, stored per world in {@code serverconfig/relicbound-server.toml}. */
public final class ServerConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue REQUIRE_UNLOCKS = BUILDER
        .comment("Whether armor sets must be unlocked through advancements before they can be crafted.")
        .define("armor.requireUnlocks", true);

    public static final ForgeConfigSpec.DoubleValue ABILITY_COOLDOWN = BUILDER
        .comment("Multiplies the cooldown of every ability. 0.5 is half as long, 0 removes cooldowns.")
        .defineInRange("armor.abilityCooldownMultiplier", 1.0, 0.0, 10.0);

    public static final ForgeConfigSpec.BooleanValue ABILITIES_HURT_PLAYERS = BUILDER
        .comment("Whether abilities can hurt other players. Teams and the PvP rule still apply.")
        .define("armor.abilitiesHurtPlayers", true);

    public static final Map<Rarity, ForgeConfigSpec.DoubleValue> CRAFTED_WEIGHTS = weights("rarity.craftedChances",
        "How often crafted and bought gear gets each rarity, relative to the others.", Rarity::craftedWeight);

    public static final Map<Rarity, ForgeConfigSpec.DoubleValue> LOOT_WEIGHTS = weights("rarity.lootChances",
        "How often found gear gets each rarity, relative to the others. Luck shifts this toward better ones.", Rarity::lootWeight);

    public static final ForgeConfigSpec.DoubleValue GEAR_DROP_CHANCE = BUILDER
        .comment("Multiplies the chance to find extra gear in chests and on monsters. 0 turns extra gear off.")
        .defineInRange("rarity.gearDropMultiplier", 1.0, 0.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue XP_MULTIPLIER = BUILDER
        .comment("Multiplies all progression XP. This does not change Minecraft's own experience.")
        .defineInRange("progression.xpMultiplier", 1.0, 0.0, 100.0);

    public static final ForgeConfigSpec.BooleanValue EQUIPMENT_REQUIREMENTS = BUILDER
        .comment("Whether rare gear and armor sets need a player level before their powers work.")
        .define("progression.equipmentRequirements", true);

    public static final ForgeConfigSpec.IntValue RESET_COST = BUILDER
        .comment("Minecraft experience levels it costs to take back all stat and skill points.")
        .defineInRange("progression.resetCost", 5, 0, 1000);

    public static final ForgeConfigSpec.BooleanValue DUNGEON_REQUIREMENTS = BUILDER
        .comment("Whether dungeons need a player level, and Heroic and Nightmare a win on the difficulty before.")
        .define("dungeons.requirements", true);

    public static final ForgeConfigSpec.IntValue EMPTY_DUNGEON_MINUTES = BUILDER
        .comment("How many minutes a dungeon stays open while nobody is inside.")
        .defineInRange("dungeons.emptyMinutes", 10, 1, 1440);

    public static final ForgeConfigSpec.IntValue MAX_DUNGEONS = BUILDER
        .comment("How many dungeons can be open at the same time.")
        .defineInRange("dungeons.maxOpen", 10, 1, 200);

    public static final ForgeConfigSpec.DoubleValue KEY_DROP_CHANCE = BUILDER
        .comment("Multiplies the chance to find dungeon keys in chests and on monsters. Keys can be crafted either way.")
        .defineInRange("dungeons.keyDropMultiplier", 1.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue ARTIFACT_DROP_CHANCE = BUILDER
        .comment("Multiplies the chance to find artifacts and cursed shards in chests and on monsters. Bosses always drop theirs.")
        .defineInRange("artifacts.dropMultiplier", 1.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue ARTIFACT_XP = BUILDER
        .comment("Multiplies how fast worn artifacts level up.")
        .defineInRange("artifacts.xpMultiplier", 1.0, 0.0, 100.0);

    public static final ForgeConfigSpec.IntValue MONOLITH_COST = BUILDER
        .comment("Cursed shards it costs to wake the boss of a cursed shrine.")
        .defineInRange("artifacts.monolithCost", 3, 0, 64);

    public static final ForgeConfigSpec.IntValue MONOLITH_RECOVERY_MINUTES = BUILDER
        .comment("Minutes until the boss of a cursed shrine can be woken again after it was beaten. Counts only while the area is loaded.")
        .defineInRange("artifacts.monolithRecoveryMinutes", 40, 1, 1440);

    /** Must stay below every setting: building the spec closes the list. */
    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }

    private static Map<Rarity, ForgeConfigSpec.DoubleValue> weights(String path, String comment, ToDoubleFunction<Rarity> defaultWeight) {
        Map<Rarity, ForgeConfigSpec.DoubleValue> weights = new EnumMap<>(Rarity.class);
        BUILDER.comment(comment).push(path);
        for (Rarity rarity : Rarity.values()) {
            weights.put(rarity, BUILDER.defineInRange(rarity.getSerializedName(), defaultWeight.applyAsDouble(rarity), 0.0, 1000.0));
        }
        BUILDER.pop(path.split("\\.").length);
        return Collections.unmodifiableMap(weights);
    }
}
