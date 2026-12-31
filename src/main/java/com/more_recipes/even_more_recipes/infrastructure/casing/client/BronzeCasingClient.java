package com.more_recipes.even_more_recipes.infrastructure.casing.client;

import com.more_recipes.even_more_recipes.infrastructure.casing.BronzeCasing;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of I1: the Bronze Casing's connected textures (the same layout as the Steel Casing's), the model
 * swaps, and the renderers and Flywheel visuals of the encased blocks.
 */
public final class BronzeCasingClient {

    private BronzeCasingClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "infrastructure/bronze",
            BronzeCasing.BRONZE_CASING, BronzeCasing.BRONZE_ENCASED_SHAFT, BronzeCasing.BRONZE_ENCASED_COGWHEEL, BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL,
            BronzeCasing.BRONZE_ENCASED_SHAFT_BE, BronzeCasing.BRONZE_ENCASED_COGWHEEL_BE, BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL_BE);
    }
}
