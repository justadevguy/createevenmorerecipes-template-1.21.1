package com.more_recipes.even_more_recipes.casing_expansion;

import java.util.Locale;

import net.minecraft.world.level.material.MapColor;

/**
 * Shared constants for the three casing tiers expanded by this update:
 * Cast Iron (heavy bulk &amp; thermal), Steel (industrial throughput), and Titanium (high-speed precision).
 * JEI info pages and gameplay logic read directly from this enum so numbers never drift.
 */
public enum CasingTier {

    CAST_IRON(
        "cast_iron",
        "Cast Iron",
        "heavy_mechanism",
        "cast_iron_casing",
        MapColor.TERRACOTTA_GRAY,
        // Chain conveyor: 2x range (vs Create 32), 1.0x speed, 10 max links, 2.0 SU/RPM, supports crates
        64, 1.0f, 10, 2.0f, true,
        // Packager / drive: 1.5x base speed, 2x internal buffer, 32 RPM/step drive (same as copper), 6 SU/RPM
        1.5f, 2, 32.0f, 6.0f,
        // Frogport: 20 block reach, 1.5x throw/catch speed, 2x catch buffer
        20, 1.5f, 2,
        // Factory gauge: 18 inputs, 32 range, 40 tick interval, 2 crafts, 18 restock stacks
        18, 32, 40, 2, 18,
        // Route cost discount on hubs (0 = none)
        0
    ),
    STEEL(
        "steel",
        "Steel",
        "structural_mechanism",
        "steel_casing",
        MapColor.METAL,
        // Chain conveyor: 2.5x range, 2.0x speed, 16 max links, 1.5 SU/RPM
        80, 2.0f, 16, 1.5f, false,
        // Packager / drive: 2.0x base speed, 2x internal buffer, 16 RPM/step (2x per 32 RPM), 6 SU/RPM
        2.0f, 2, 16.0f, 6.0f,
        // Frogport: 24 block reach, 2.0x throw/catch speed, 2x catch buffer
        24, 2.0f, 2,
        // Factory gauge: 27 inputs, 128 range, 12 tick interval, 6 crafts, 36 restock stacks
        27, 128, 12, 6, 36,
        // Route cost discount on hubs
        1
    ),
    TITANIUM(
        "titanium",
        "Titanium",
        "aero_mechanism",
        "titanium_casing",
        MapColor.COLOR_LIGHT_BLUE,
        // Chain conveyor: 4x range, 3.5x speed, 24 max links, 1.0 SU/RPM
        128, 3.5f, 24, 1.0f, false,
        // Packager / drive: 4.0x base speed, 4x internal buffer, 10.67 RPM/step (3x per 32 RPM), 4 SU/RPM
        4.0f, 4, 32.0f / 3.0f, 4.0f,
        // Frogport: 32 block reach, 3.0x throw/catch speed, 3x catch buffer
        32, 3.0f, 3,
        // Factory gauge: 27 inputs (per user decision), 256 range, 6 tick interval, 16 crafts, 54 restock stacks
        27, 256, 6, 16, 54,
        // Route cost discount on hubs
        2
    );

    public final String id;
    public final String displayName;
    public final String mechanismId;
    public final String casingId;
    public final MapColor mapColor;

    // Chain conveyor stats
    public final int chainRange;
    public final float chainSpeedMultiplier;
    public final int maxConnections;
    public final float chainStressImpact;
    public final boolean carriesCrates;

    // Packager / drive stats
    public final float packagerBaseSpeed;
    public final int packagerBufferMultiplier;
    public final float driveRpmPerStep;
    public final float driveStressImpact;

    // Frogport stats
    public final int frogportReach;
    public final float frogportSpeedMultiplier;
    public final int frogportCatchBufferMultiplier;

    // Factory gauge stats
    public final int gaugeMaxInputs;
    public final int gaugeRange;
    public final int gaugeRequestInterval;
    public final int gaugeMaxCrafts;
    public final int gaugeRestockStacks;

    // Routing discount
    public final int routeCostDiscount;

    CasingTier(String id, String displayName, String mechanismId, String casingId, MapColor mapColor,
               int chainRange, float chainSpeedMultiplier, int maxConnections, float chainStressImpact, boolean carriesCrates,
               float packagerBaseSpeed, int packagerBufferMultiplier, float driveRpmPerStep, float driveStressImpact,
               int frogportReach, float frogportSpeedMultiplier, int frogportCatchBufferMultiplier,
               int gaugeMaxInputs, int gaugeRange, int gaugeRequestInterval, int gaugeMaxCrafts, int gaugeRestockStacks,
               int routeCostDiscount) {
        this.id = id;
        this.displayName = displayName;
        this.mechanismId = mechanismId;
        this.casingId = casingId;
        this.mapColor = mapColor;
        this.chainRange = chainRange;
        this.chainSpeedMultiplier = chainSpeedMultiplier;
        this.maxConnections = maxConnections;
        this.chainStressImpact = chainStressImpact;
        this.carriesCrates = carriesCrates;
        this.packagerBaseSpeed = packagerBaseSpeed;
        this.packagerBufferMultiplier = packagerBufferMultiplier;
        this.driveRpmPerStep = driveRpmPerStep;
        this.driveStressImpact = driveStressImpact;
        this.frogportReach = frogportReach;
        this.frogportSpeedMultiplier = frogportSpeedMultiplier;
        this.frogportCatchBufferMultiplier = frogportCatchBufferMultiplier;
        this.gaugeMaxInputs = gaugeMaxInputs;
        this.gaugeRange = gaugeRange;
        this.gaugeRequestInterval = gaugeRequestInterval;
        this.gaugeMaxCrafts = gaugeMaxCrafts;
        this.gaugeRestockStacks = gaugeRestockStacks;
        this.routeCostDiscount = routeCostDiscount;
    }

    public String prefix(String suffix) {
        return id + "_" + suffix;
    }

    public String gatedTag(String form) {
        return "createevenmorerecipes:gated/" + form + "/" + id;
    }

    public String upperName() {
        return displayName.toUpperCase(Locale.ROOT);
    }

    /** Highest chain conveyor reach across all casing tiers. */
    public static int maxChainRange() {
        return TITANIUM.chainRange;
    }

    /** Highest frogport reach across all casing tiers. */
    public static int maxFrogportReach() {
        return TITANIUM.frogportReach;
    }
}
