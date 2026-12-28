package com.relicbound.config;

import com.relicbound.Relicbound;
import com.relicbound.rarity.Rarity;
import net.minecraft.resources.Identifier;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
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

    public static final ForgeConfigSpec.BooleanValue ABILITIES_HURT_ANIMALS = BUILDER
        .comment("Whether abilities can hurt mobs that are not hostile, such as cows, villagers and pets.")
        .define("armor.abilitiesHurtPeacefulMobs", true);

    public static final ForgeConfigSpec.BooleanValue PROTECT_VILLAGERS = BUILDER
        .comment("Whether villagers, merchants and other people of villages are safe from abilities.")
        .define("armor.protectVillagers", false);

    public static final ForgeConfigSpec.BooleanValue PROTECT_PETS = BUILDER
        .comment("Whether tamed animals are safe from abilities, whoever they belong to.")
        .define("armor.protectPets", false);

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

    public static final ForgeConfigSpec.BooleanValue VILLAGE_DETECTION = BUILDER
        .comment("Whether Minecraft's own villages become living villages when a player comes close.")
        .define("villages.detectVillages", true);

    public static final ForgeConfigSpec.BooleanValue VILLAGE_BUILDINGS = BUILDER
        .comment("Whether growing villages put up buildings. Without them, people still move in.")
        .define("villages.buildings", true);

    public static final ForgeConfigSpec.IntValue BUILD_TICKS = BUILDER
        .comment("Ticks between two blocks of a new building. 20 ticks are one second.")
        .defineInRange("villages.ticksPerBlock", 6, 1, 200);

    public static final ForgeConfigSpec.DoubleValue VILLAGE_GROWTH = BUILDER
        .comment("Multiplies how fast villages gain prosperity.")
        .defineInRange("villages.growthMultiplier", 1.0, 0.1, 100.0);

    public static final ForgeConfigSpec.BooleanValue VILLAGE_EVENTS = BUILDER
        .comment("Whether attacks, festivals and fallen stars happen in villages.")
        .define("villages.events", true);

    public static final ForgeConfigSpec.DoubleValue DAYS_BETWEEN_EVENTS = BUILDER
        .comment("Average number of days between two events in a village.")
        .defineInRange("villages.daysBetweenEvents", 2.5, 0.05, 100.0);

    public static final ForgeConfigSpec.BooleanValue TRAVELING_MERCHANTS = BUILDER
        .comment("Whether traveling merchants visit players.")
        .define("villages.travelingMerchants", true);

    public static final ForgeConfigSpec.DoubleValue DAYS_BETWEEN_TRAVELERS = BUILDER
        .comment("Average number of days between two traveling merchants.")
        .defineInRange("villages.daysBetweenMerchants", 2.0, 0.05, 100.0);

    public static final ForgeConfigSpec.DoubleValue SHOP_PRICES = BUILDER
        .comment("Multiplies the price of everything NPCs sell for emeralds.")
        .defineInRange("villages.priceMultiplier", 1.0, 0.1, 10.0);

    public static final ForgeConfigSpec.IntValue MAX_QUESTS = BUILDER
        .comment("How many quests a player can have at the same time.")
        .defineInRange("quests.maxActive", 5, 1, 20);

    public static final ForgeConfigSpec.BooleanValue REALM_REQUIREMENTS = BUILDER
        .comment("Whether each realm needs a player level and a beaten boss before a player may enter.")
        .define("realms.requirements", true);

    public static final ForgeConfigSpec.IntValue RULER_RECOVERY_MINUTES = BUILDER
        .comment("Minutes until the ruler of a realm can be woken again at the same monolith. Counts only while the area is loaded.")
        .defineInRange("realms.rulerRecoveryMinutes", 10, 1, 1440);

    public static final ForgeConfigSpec.DoubleValue REALM_CREATURES = BUILDER
        .comment("Share of monsters that appear in the realms. 0.5 is half as many, 0 turns them off.")
        .defineInRange("realms.monsterMultiplier", 1.0, 0.0, 1.0);

    public static final ForgeConfigSpec.BooleanValue PARAGON_LEVELS = BUILDER
        .comment("Whether players keep gaining Paragon levels after the highest level.")
        .define("progression.paragonLevels", true);

    public static final ForgeConfigSpec.BooleanValue REQUIRE_RACE = BUILDER
        .comment("Whether players have to choose a race before they can do anything. Otherwise they can choose one in the character screen.")
        .define("races.requireSelection", true);

    public static final ForgeConfigSpec.DoubleValue RACE_BONUSES = BUILDER
        .comment("Multiplies racial stat bonuses and passive abilities. 0 turns them off.")
        .defineInRange("races.bonusMultiplier", 1.0, 0.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue RACE_WEAKNESSES = BUILDER
        .comment("Multiplies racial stat penalties and weaknesses. 0 turns them off.")
        .defineInRange("races.weaknessMultiplier", 1.0, 0.0, 10.0);

    public static final ForgeConfigSpec.BooleanValue RACE_SIZES = BUILDER
        .comment("Whether some races are a little smaller or bigger than others.")
        .define("races.sizes", true);

    public static final ForgeConfigSpec.DoubleValue STAMINA_DRAIN = BUILDER
        .comment("Multiplies how fast animal forms and the breath of dragonborn use up stamina. 0 lets players keep them up.")
        .defineInRange("races.staminaDrain", 1.0, 0.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue STAMINA_COST = BUILDER
        .comment("Multiplies the stamina racial abilities cost. 0 makes them free.")
        .defineInRange("races.staminaCost", 1.0, 0.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue STAMINA_RECOVERY = BUILDER
        .comment("Multiplies how fast stamina comes back.")
        .defineInRange("races.staminaRecovery", 1.0, 0.1, 10.0);

    public static final ForgeConfigSpec.BooleanValue RACE_FLIGHT = BUILDER
        .comment("Whether races with wings can fly.")
        .define("races.flight", true);

    public static final ForgeConfigSpec.BooleanValue RACE_DUNGEON_FLIGHT = BUILDER
        .comment("Whether they can also fly inside dungeons, over traps and puzzles.")
        .define("races.flightInDungeons", false);

    public static final ForgeConfigSpec.BooleanValue RACE_TIRING_WINGS = BUILDER
        .comment("Whether wings tire in the air and have to rest on the ground. Otherwise flying is like in creative mode.")
        .define("races.tiringWings", false);

    public static final ForgeConfigSpec.DoubleValue RACE_FLIGHT_TIME = BUILDER
        .comment("Multiplies how long tiring wings carry a player.")
        .defineInRange("races.flightTimeMultiplier", 1.0, 0.1, 100.0);

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DISABLED_RACES = races("races.disabled",
        "Races nobody can choose, such as [\"relicbound:angel\"]. Players who already are one stay what they are.");

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> OPEN_RACES = races("races.openToEveryone",
        "Races that everyone can choose right away, whatever they usually need.");

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> LOCKED_RACES = races("races.locked",
        "Races that can only be chosen after an administrator has unlocked them for a player.");

    public static final ForgeConfigSpec.BooleanValue PRIMORDIAL_ENABLED = BUILDER
        .comment("Whether primordial items can be found. Turning this off does not take away any.")
        .define("primordials.enabled", true);

    public static final ForgeConfigSpec.IntValue PRIMORDIAL_LEVEL = BUILDER
        .comment("Level at which primordial items can be found and wielded. Their second and third power need 5 and 10 levels more, up to the highest level.")
        .defineInRange("primordials.requiredLevel", 40, 1, 150);

    public static final ForgeConfigSpec.BooleanValue PRIMORDIAL_BOUND = BUILDER
        .comment("Whether a primordial item only works for whoever found it, and returns to them from anyone else.")
        .define("primordials.boundToFinder", true);

    public static final ForgeConfigSpec.BooleanValue PRIMORDIAL_UNIQUE = BUILDER
        .comment("Whether each element can be found only once in the whole world. Otherwise every player can find each of them once.")
        .define("primordials.onePerWorld", false);

    public static final ForgeConfigSpec.DoubleValue PRIMORDIAL_POWER = BUILDER
        .comment("Multiplies the damage and healing of primordial powers.")
        .defineInRange("primordials.powerMultiplier", 1.0, 0.1, 10.0);

    public static final ForgeConfigSpec.DoubleValue PRIMORDIAL_PVP = BUILDER
        .comment("Multiplies the damage of primordial powers against other players, on top of the one above.")
        .defineInRange("primordials.playerDamageMultiplier", 0.5, 0.0, 10.0);

    public static final ForgeConfigSpec.IntValue PRIMORDIAL_RETRY = BUILDER
        .comment("Minutes until a player who failed a trial can try the same one again.")
        .defineInRange("primordials.retryMinutes", 20, 0, 10080);

    public static final ForgeConfigSpec.DoubleValue PRIMORDIAL_FIRE_CHANCE = BUILDER
        .comment("Chance that beating the Ember Foundry on Nightmare gives the item of Fire. 0.02 is 2 in 100.")
        .defineInRange("primordials.fireChance", 0.02, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue PRIMORDIAL_STORM_CHANCE = BUILDER
        .comment("Chance, every 3 seconds in a thunderstorm under open sky, that Lightning notices a player.")
        .defineInRange("primordials.stormChance", 0.0006, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue PRIMORDIAL_SHADOW_CHANCE = BUILDER
        .comment("Chance, every 3 seconds alone and without light in the Umbral Expanse, that Dark notices a player.")
        .defineInRange("primordials.shadowChance", 0.0004, 0.0, 1.0);

    public static final ForgeConfigSpec.BooleanValue DOWNED = BUILDER
        .comment("Whether players who would die lie on the ground first, so that others can help them up.")
        .define("resurrection.downedState", true);

    public static final ForgeConfigSpec.IntValue DOWNED_SECONDS = BUILDER
        .comment("Seconds until a player who is down dies.")
        .defineInRange("resurrection.bleedOutSeconds", 45, 1, 600);

    public static final ForgeConfigSpec.IntValue DOWNED_ALONE_SECONDS = BUILDER
        .comment("The same for players who have nobody close to them who could help.")
        .defineInRange("resurrection.bleedOutSecondsAlone", 12, 1, 600);

    public static final ForgeConfigSpec.DoubleValue DOWNED_HELP_SECONDS = BUILDER
        .comment("Seconds it takes one player to help another one up.")
        .defineInRange("resurrection.reviveSeconds", 5.0, 0.0, 60.0);

    public static final ForgeConfigSpec.DoubleValue DOWNED_HEALTH = BUILDER
        .comment("Share of their health that players get up with when someone helped them. 0.3 is 30%.")
        .defineInRange("resurrection.reviveHealth", 0.3, 0.01, 1.0);

    public static final ForgeConfigSpec.BooleanValue DOWNED_INTERRUPT = BUILDER
        .comment("Whether being hurt interrupts players who help someone up.")
        .define("resurrection.damageInterruptsRevive", true);

    public static final ForgeConfigSpec.BooleanValue DEATH_GIFTS = BUILDER
        .comment("Whether each race has its own way to cheat death.")
        .define("resurrection.raceGifts", true);

    public static final ForgeConfigSpec.IntValue DEATH_GIFT_MINUTES = BUILDER
        .comment("Minutes until a player can use the gift of their race again.")
        .defineInRange("resurrection.raceGiftMinutes", 10, 0, 1440);

    public static final ForgeConfigSpec.BooleanValue SOULS = BUILDER
        .comment("Whether players who die leave a soul behind.")
        .define("resurrection.souls", true);

    public static final ForgeConfigSpec.BooleanValue SOULS_KEEP_ITEMS = BUILDER
        .comment("Whether the soul keeps the items and the experience a player drops. If not, they lie on the ground as in Minecraft.")
        .define("resurrection.soulsKeepItems", true);

    public static final ForgeConfigSpec.DoubleValue SOUL_XP = BUILDER
        .comment("Share of the progression XP since the last level that a soul takes along until it is found. Levels are never lost.")
        .defineInRange("resurrection.soulXpShare", 0.25, 0.0, 1.0);

    public static final ForgeConfigSpec.BooleanValue MASTERY = BUILDER
        .comment("Whether players can master kinds of weapons.")
        .define("mastery.enabled", true);

    public static final ForgeConfigSpec.DoubleValue MASTERY_XP = BUILDER
        .comment("Multiplies mastery XP. 2 is twice as fast.")
        .defineInRange("mastery.xpMultiplier", 1.0, 0.0, 100.0);

    /** Must stay below every setting: building the spec closes the list. */
    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }

    private static ForgeConfigSpec.ConfigValue<List<? extends String>> races(String path, String comment) {
        return BUILDER.comment(comment).defineListAllowEmpty(List.of(path.split("\\.")), List::of, entry -> entry instanceof String name && Identifier.tryParse(name) != null);
    }

    /** Whether a list of races has one of them. {@code relicbound:} can be left out. */
    public static boolean contains(ForgeConfigSpec.ConfigValue<List<? extends String>> list, Identifier race) {
        return list.get().stream().anyMatch(name -> name.equals(race.toString()) || race.getNamespace().equals(Relicbound.MOD_ID) && name.equals(race.getPath()));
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
