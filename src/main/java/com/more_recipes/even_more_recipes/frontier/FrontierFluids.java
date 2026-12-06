package com.more_recipes.even_more_recipes.frontier;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

/**
 * The Frontier update's fluids. Like the Industry's and Foundry's they have no block or bucket and are drawn with the
 * shared slurry textures in their own tint ({@code FrontierClient}). Lang: {@code fluid_type.createevenmorerecipes.<id>}.
 * Reused from other updates (not registered here): {@code createevenmorerecipes:molten_zinc} (Galvanizing Vat bath),
 * {@code createevenmorerecipes:ethanol} (Pot Still product), {@code createevenmorerecipes:plant_oil}.
 */
public final class FrontierFluids {

    /** Tannin: Bark steeped in water; tans hides and Rotten Flesh into leather in the Tanning Vat. Dark tea brown. */
    public static final OreProcessing.Slurry TANNIN = OreProcessing.slurry("tannin", 0xFF6B3A1E, false);
    /** Mash: crops and sugar mixed with water; the Pot Still distils it into Ethanol. Oatmeal beige. */
    public static final OreProcessing.Slurry MASH = OreProcessing.slurry("mash", 0xFFC9B27C, false);
    /** Liquid Fertilizer: bone meal / Rich Compost in water; boosts the Irrigation Sprinkler. Murky green. */
    public static final OreProcessing.Slurry LIQUID_FERTILIZER = OreProcessing.slurry("liquid_fertilizer", 0xFF5E7A2E, false);

    private FrontierFluids() {}

    public static List<OreProcessing.Slurry> all() {
        return List.of(TANNIN, MASH, LIQUID_FERTILIZER);
    }

    /** Loading the class registers the fluids (on OreProcessing's registers, which the mod constructor binds). */
    static void init() {}
}
