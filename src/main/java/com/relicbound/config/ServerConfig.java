package com.relicbound.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Gameplay settings chosen by the server and sent to its players, stored per world in {@code serverconfig/relicbound-server.toml}. */
public final class ServerConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue REQUIRE_UNLOCKS = BUILDER
        .comment("Whether armor sets must be unlocked through advancements before they can be crafted.")
        .define("armor.requireUnlocks", true);

    public static final ForgeConfigSpec.DoubleValue ABILITY_COOLDOWN = BUILDER
        .comment("Multiplies the cooldown of every armor ability. 0.5 is half as long, 0 removes cooldowns.")
        .defineInRange("armor.abilityCooldownMultiplier", 1.0, 0.0, 10.0);

    public static final ForgeConfigSpec.BooleanValue ABILITIES_HURT_PLAYERS = BUILDER
        .comment("Whether armor abilities can hurt other players. Teams and the PvP rule still apply.")
        .define("armor.abilitiesHurtPlayers", true);

    /** Must stay below every setting: building the spec closes the list. */
    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }
}
