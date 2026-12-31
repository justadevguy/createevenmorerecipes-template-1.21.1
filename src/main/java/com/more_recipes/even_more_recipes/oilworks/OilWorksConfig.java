package com.more_recipes.even_more_recipes.oilworks;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Oil Works settings (COMMON, file {@code createevenmorerecipes-oilworks.toml}). Keep this file minimal: one line per setting. */
public final class OilWorksConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue OFFSHORE_BLOWOUT_PERCENT = BUILDER
        .comment("Chance in percent per minute that a running Offshore Wellhead with no Oil Boom within 4 blocks blows out and spills an Oil Slick (0 turns blowouts off)")
        .defineInRange("offshoreBlowoutPercentPerMinute", 1.0, 0.0, 100.0);

    public static final ModConfigSpec.BooleanValue GUSHER_SPILLS = BUILDER
        .comment("A drilling gusher (deep reservoir hit with no Blowout Preventer) puts a few Oil Slicks around the well")
        .define("gusherSpills", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private OilWorksConfig() {}

    /** Called once from the mod constructor. */
    public static void register() {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, SPEC, "createevenmorerecipes-oilworks.toml");
    }

    public static boolean gusherSpills() {
        try {
            return GUSHER_SPILLS.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    /** Blowout percent per minute; the default if the file is not loaded yet. */
    public static double blowoutPercent() {
        try {
            return OFFSHORE_BLOWOUT_PERCENT.get();
        } catch (IllegalStateException e) {
            return 1.0;
        }
    }
}
