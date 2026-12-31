package com.more_recipes.even_more_recipes.foundry.casing.client;

import com.more_recipes.even_more_recipes.foundry.casing.CastIronCasing;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of F9b: the Cast Iron Casing's connected textures (the same layout as the Steel Casing's), the model
 * swaps, and the renderers and Flywheel visuals of the encased blocks.
 */
public final class CastIronCasingClient {

    private CastIronCasingClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "cast_iron",
            CastIronCasing.CAST_IRON_CASING, CastIronCasing.CAST_IRON_ENCASED_SHAFT, CastIronCasing.CAST_IRON_ENCASED_COGWHEEL, CastIronCasing.CAST_IRON_ENCASED_LARGE_COGWHEEL,
            CastIronCasing.CAST_IRON_ENCASED_SHAFT_BE, CastIronCasing.CAST_IRON_ENCASED_COGWHEEL_BE, CastIronCasing.CAST_IRON_ENCASED_LARGE_COGWHEEL_BE);
    }
}
