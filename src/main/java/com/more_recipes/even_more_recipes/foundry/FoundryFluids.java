package com.more_recipes.even_more_recipes.foundry;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

/**
 * The Foundry update's fluids. Like the Industry's they have no block or bucket and are drawn with the shared slurry
 * textures in their own tint ({@code FoundryClient}). Lang: {@code fluid_type.createevenmorerecipes.<id>}.
 */
public final class FoundryFluids {

    /** Molten Cast Iron: tapped from a white-hot Blast Furnace, blown into Steel by the Bessemer Converter. 90 mB = 1 ingot. */
    public static final OreProcessing.Slurry MOLTEN_CAST_IRON = OreProcessing.slurry("molten_cast_iron", 0xFFE0602A, false);
    /** Coke Oven Gas: a byproduct of coking coal; a WARM fuel for the Hot Blast Stove. Pale yellow-grey. */
    public static final OreProcessing.Slurry COKE_OVEN_GAS = OreProcessing.slurry("coke_oven_gas", 0xFFCFC9A6, false);

    private FoundryFluids() {}

    public static List<OreProcessing.Slurry> all() {
        return List.of(MOLTEN_CAST_IRON, COKE_OVEN_GAS);
    }

    /** Loading the class registers the fluids (on OreProcessing's registers, which the mod constructor binds). */
    static void init() {}
}
