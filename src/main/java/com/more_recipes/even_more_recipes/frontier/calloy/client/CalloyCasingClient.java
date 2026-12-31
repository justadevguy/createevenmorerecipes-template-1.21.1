package com.more_recipes.even_more_recipes.frontier.calloy.client;

import com.more_recipes.even_more_recipes.frontier.calloy.CalloyCasing;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of FR22 Calloy Casing: connected textures, model swaps, renderers and Flywheel visuals.
 */
public final class CalloyCasingClient {

    private CalloyCasingClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "calloy",
            CalloyCasing.CALLOY_CASING, CalloyCasing.CALLOY_ENCASED_SHAFT, CalloyCasing.CALLOY_ENCASED_COGWHEEL, CalloyCasing.CALLOY_ENCASED_LARGE_COGWHEEL,
            CalloyCasing.CALLOY_ENCASED_SHAFT_BE, CalloyCasing.CALLOY_ENCASED_COGWHEEL_BE, CalloyCasing.CALLOY_ENCASED_LARGE_COGWHEEL_BE);
    }
}
