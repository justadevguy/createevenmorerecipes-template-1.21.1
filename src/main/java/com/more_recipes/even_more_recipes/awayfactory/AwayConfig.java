package com.more_recipes.even_more_recipes.awayfactory;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config of the Away Factory. It can only lower what the Ledgers pay: the caps of 75% and 8 hours stay. */
public final class AwayConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue ENABLED = BUILDER
        .comment("Whether Factory Ledgers measure and pay at all. Off: time away is not saved up for later.")
        .define("enabled", true);
    private static final ModConfigSpec.IntValue SPEED_CAP = BUILDER
        .comment("Highest share of the measured speed any Ledger pays, in percent.")
        .defineInRange("maxSpeedPercent", 75, 0, 75);
    private static final ModConfigSpec.IntValue MAX_HOURS = BUILDER
        .comment("Longest trip any Ledger pays, in hours of game time.")
        .defineInRange("maxHoursPerTrip", 8, 0, 8);
    private static final ModConfigSpec.IntValue HARVEST = BUILDER
        .comment("Most items a Harvest Dock setup gives per hour away.")
        .defineInRange("harvestPerHour", 256, 0, 256);
    private static final ModConfigSpec.BooleanValue REPORT = BUILDER
        .comment("Whether the owner gets a chat report after a payout.")
        .define("report", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private AwayConfig() {}

    static void register() {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.SERVER, SPEC, "createevenmorerecipes-away.toml");
    }

    static boolean enabled() {
        return !SPEC.isLoaded() || ENABLED.get();
    }

    static double speedCap() {
        return (SPEC.isLoaded() ? SPEED_CAP.get() : 75) / 100.0;
    }

    static int maxHours() {
        return SPEC.isLoaded() ? MAX_HOURS.get() : 8;
    }

    static int harvestPerHour() {
        return SPEC.isLoaded() ? HARVEST.get() : 256;
    }

    static boolean report() {
        return !SPEC.isLoaded() || REPORT.get();
    }
}
