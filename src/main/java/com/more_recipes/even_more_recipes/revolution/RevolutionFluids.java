package com.more_recipes.even_more_recipes.revolution;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

/**
 * Fluids added by the Industrial Revolution update. Uses {@link OreProcessing#slurry} (bucketless, blockless)
 * with client tints registered in {@code RevolutionClient}.
 */
public final class RevolutionFluids {

    /** Producer Gas (syngas) from the Producer Gasifier. Pale straw-grey, flammable gas/fuel. */
    public static final OreProcessing.Slurry PRODUCER_GAS = OreProcessing.slurry("producer_gas", 0xFFD4C8A8, false);

    private RevolutionFluids() {}

    public static List<OreProcessing.Slurry> all() {
        return List.of(PRODUCER_GAS);
    }

    static void init() {}
}
