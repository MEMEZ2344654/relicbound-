package com.relicbound.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Settings read by both clients and servers, stored in {@code config/relicbound-common.toml}. */
public final class CommonConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue LOG_CONTENT_SUMMARY = BUILDER
        .comment("Write the number of loaded Relicbound blocks and items to the log at startup.")
        .define("logContentSummary", true);

    /** Must stay below every setting: building the spec closes the list. */
    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private CommonConfig() {
    }
}
