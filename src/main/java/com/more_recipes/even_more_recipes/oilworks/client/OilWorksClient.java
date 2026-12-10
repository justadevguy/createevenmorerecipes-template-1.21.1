package com.more_recipes.even_more_recipes.oilworks.client;

import net.neoforged.bus.api.IEventBus;

/** Client side of Oil Works; one line per stage client class in {@link #init}. */
public final class OilWorksClient {
    private OilWorksClient() {}

    public static void init(IEventBus modEventBus) {
        // one line per stage: XxxClient.init(modEventBus);
        OilUnitsClient.init(modEventBus); // S1
        OilSourcesClient.init(modEventBus);
        OilFuelClient.init(modEventBus); // S3
    }
}
