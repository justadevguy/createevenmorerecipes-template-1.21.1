package com.more_recipes.even_more_recipes.frontier.galvanized.client;

import com.more_recipes.even_more_recipes.frontier.galvanized.GalvanizedCasing;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of FR11: the Galvanized Casing's connected textures (the same layout as the Steel Casing's), the model
 * swaps, and the renderers and Flywheel visuals of the encased blocks.
 */
public final class GalvanizedCasingClient {

    private GalvanizedCasingClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "galvanized",
            GalvanizedCasing.GALVANIZED_CASING, GalvanizedCasing.GALVANIZED_ENCASED_SHAFT, GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL, GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL,
            GalvanizedCasing.GALVANIZED_ENCASED_SHAFT_BE, GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL_BE, GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL_BE);
    }
}
