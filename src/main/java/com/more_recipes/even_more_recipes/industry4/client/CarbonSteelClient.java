package com.more_recipes.even_more_recipes.industry4.client;

import com.more_recipes.even_more_recipes.industry4.decor.CarbonSteelDecor;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of Carbon Steel: connected textures for Carbon Steel Casing and encased shaft/cogwheels, plus their
 * renderers and Flywheel visuals.
 */
public final class CarbonSteelClient {

    private CarbonSteelClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "carbon_steel",
            CarbonSteelDecor.CARBON_STEEL_CASING, CarbonSteelDecor.CARBON_STEEL_ENCASED_SHAFT, CarbonSteelDecor.CARBON_STEEL_ENCASED_COGWHEEL, CarbonSteelDecor.CARBON_STEEL_ENCASED_LARGE_COGWHEEL,
            CarbonSteelDecor.CARBON_STEEL_ENCASED_SHAFT_BE, CarbonSteelDecor.CARBON_STEEL_ENCASED_COGWHEEL_BE, CarbonSteelDecor.CARBON_STEEL_ENCASED_LARGE_COGWHEEL_BE);
    }
}
