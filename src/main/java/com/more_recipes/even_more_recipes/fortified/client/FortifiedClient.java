package com.more_recipes.even_more_recipes.fortified.client;

import com.more_recipes.even_more_recipes.fortified.decor.FortifiedDecor;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of Fortified: connected textures for Fortified Casing and encased shaft/cogwheels, plus their
 * renderers and Flywheel visuals.
 */
public final class FortifiedClient {

    private FortifiedClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "fortified_steel",
            FortifiedDecor.FORTIFIED_CASING, FortifiedDecor.FORTIFIED_ENCASED_SHAFT, FortifiedDecor.FORTIFIED_ENCASED_COGWHEEL, FortifiedDecor.FORTIFIED_ENCASED_LARGE_COGWHEEL,
            FortifiedDecor.FORTIFIED_ENCASED_SHAFT_BE, FortifiedDecor.FORTIFIED_ENCASED_COGWHEEL_BE, FortifiedDecor.FORTIFIED_ENCASED_LARGE_COGWHEEL_BE);
    }
}
