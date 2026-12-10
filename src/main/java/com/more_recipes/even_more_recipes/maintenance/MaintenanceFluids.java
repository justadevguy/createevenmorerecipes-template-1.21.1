package com.more_recipes.even_more_recipes.maintenance;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

/**
 * The Maintenance update's fluids: bucketless, blockless slurries tinted by {@code MaintenanceClient}.
 * Lang {@code fluid_type.createevenmorerecipes.<id>}.
 */
public final class MaintenanceFluids {

    /** Cryo Coolant: the top Cooling grade (x1.5, cap +0.5). Coolant + Polished Frost Quartz in a Cryo Chiller. */
    public static final OreProcessing.Slurry CRYO_COOLANT = OreProcessing.slurry("cryo_coolant", 0xFF9FF4FF, false);
    /** Soluble Oil: Cutting Fluid x0.75 wear (Plant Oil + Water + Soap). */
    public static final OreProcessing.Slurry SOLUBLE_OIL = OreProcessing.slurry("soluble_oil", 0xFFE8E0C0, false);
    /** Sulfurized Cutting Oil: Cutting Fluid x0.5 wear (Gear Oil + Sulfur, heated). */
    public static final OreProcessing.Slurry SULFURIZED_CUTTING_OIL =
        OreProcessing.slurry("sulfurized_cutting_oil", 0xFFB08A30, false);
    /** Synthetic Cutting Fluid: Cutting Fluid x0.25 wear (Synthetic Lubricant + Glycerin + Water, heated). */
    public static final OreProcessing.Slurry SYNTHETIC_CUTTING_FLUID =
        OreProcessing.slurry("synthetic_cutting_fluid", 0xFF7FD4C8, false);

    private MaintenanceFluids() {}

    public static List<OreProcessing.Slurry> all() {
        return List.of(CRYO_COOLANT, SOLUBLE_OIL, SULFURIZED_CUTTING_OIL, SYNTHETIC_CUTTING_FLUID);
    }

    static void init() {}
}
