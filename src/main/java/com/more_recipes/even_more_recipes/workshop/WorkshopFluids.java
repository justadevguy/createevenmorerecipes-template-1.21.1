package com.more_recipes.even_more_recipes.workshop;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

/**
 * The Workshop update's fluids. Like the ore line's slurries they have no block or bucket (they live in tanks, pipes,
 * basins and Fluid Canisters) and are drawn with the shared slurry textures in their own tint
 * ({@code WorkshopClient}). Lang: {@code fluid_type.createevenmorerecipes.<id>}.
 */
public final class WorkshopFluids {

    /** Plant Oil: pressed from seeds by the Seed Oil Press; Blaze Burner fuel, candles, later Gear Oil. Golden yellow. */
    public static final OreProcessing.Slurry PLANT_OIL = OreProcessing.slurry("plant_oil", 0xFFE0B83A, false);
    /** Creosote: tar from charring wood (later stage). Very dark brown. */
    public static final OreProcessing.Slurry CREOSOTE = OreProcessing.slurry("creosote", 0xFF2E1D12, false);
    /** Biogas: from the Composter Drum (later stage); Blaze Burner fuel. Pale green. */
    public static final OreProcessing.Slurry BIOGAS = OreProcessing.slurry("biogas", 0xFFB4D99A, false);

    private WorkshopFluids() {}

    public static List<OreProcessing.Slurry> all() {
        return List.of(PLANT_OIL, CREOSOTE, BIOGAS);
    }

    /** Loading the class registers the fluids (on OreProcessing's registers, which the mod constructor binds). */
    static void init() {}
}
