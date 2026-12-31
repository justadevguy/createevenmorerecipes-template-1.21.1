package com.more_recipes.even_more_recipes.cryosteel.client;

import com.more_recipes.even_more_recipes.cryosteel.decor.CryosteelDecor;
import com.more_recipes.even_more_recipes.util.EncasedCasingClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of Cryosteel: connected textures for Cryosteel Casing and encased shaft/cogwheels, plus their
 * renderers and Flywheel visuals.
 */
public final class CryosteelClient {

    private CryosteelClient() {}

    /** From the client mod constructor: model swaps, renderers, visuals and casing connectivity (shared in {@link EncasedCasingClient}). */
    public static void init(IEventBus modEventBus) {
        EncasedCasingClient.init(modEventBus, "cryosteel",
            CryosteelDecor.CRYOSTEEL_CASING, CryosteelDecor.CRYOSTEEL_ENCASED_SHAFT, CryosteelDecor.CRYOSTEEL_ENCASED_COGWHEEL, CryosteelDecor.CRYOSTEEL_ENCASED_LARGE_COGWHEEL,
            CryosteelDecor.CRYOSTEEL_ENCASED_SHAFT_BE, CryosteelDecor.CRYOSTEEL_ENCASED_COGWHEEL_BE, CryosteelDecor.CRYOSTEEL_ENCASED_LARGE_COGWHEEL_BE);
    }
}
