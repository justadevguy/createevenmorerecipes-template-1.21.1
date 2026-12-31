package com.more_recipes.even_more_recipes.titanium.client;

import com.more_recipes.even_more_recipes.titanium.decor.TitaniumDecor;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of Titanium: connected textures for Titanium Casing and encased shaft/cogwheels, plus their
 * renderers and Flywheel visuals.
 */
public final class TitaniumClient {

    private TitaniumClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "titanium",
            TitaniumDecor.TITANIUM_CASING, TitaniumDecor.TITANIUM_ENCASED_SHAFT, TitaniumDecor.TITANIUM_ENCASED_COGWHEEL, TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL,
            TitaniumDecor.TITANIUM_ENCASED_SHAFT_BE, TitaniumDecor.TITANIUM_ENCASED_COGWHEEL_BE, TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL_BE);
    }
}
