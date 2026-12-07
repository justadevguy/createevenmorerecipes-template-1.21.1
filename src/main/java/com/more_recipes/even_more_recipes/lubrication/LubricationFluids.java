package com.more_recipes.even_more_recipes.lubrication;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

/**
 * The Lubrication update's fluids: bucketless, blockless slurries drawn in their own tint by {@code LubricationClient}.
 * Lang {@code fluid_type.createevenmorerecipes.<id>}.
 */
public final class LubricationFluids {

    /** Synthetic Lubricant: the 2x grade (Gear Oil + Glycerin, heated Mixing). Pale teal. */
    public static final OreProcessing.Slurry SYNTHETIC_LUBRICANT =
        OreProcessing.slurry("synthetic_lubricant", 0xFF7FD6C8, false);
    /** Spent Oil: what oilers give back (half of what they use). Weak burner fuel, recovered by distilling. */
    public static final OreProcessing.Slurry SPENT_OIL = OreProcessing.slurry("spent_oil", 0xFF3A3224, false);

    private LubricationFluids() {}

    public static List<OreProcessing.Slurry> all() {
        return List.of(SYNTHETIC_LUBRICANT, SPENT_OIL);
    }

    /** Loading the class registers the fluids. */
    static void init() {}
}
