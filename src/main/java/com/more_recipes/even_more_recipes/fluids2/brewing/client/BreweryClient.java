package com.more_recipes.even_more_recipes.fluids2.brewing.client;

import com.more_recipes.even_more_recipes.fluids2.carbonating.client.CarbonatingClient;
import com.more_recipes.even_more_recipes.fluids2.juicing.client.JuiceClient;

import net.neoforged.bus.api.IEventBus;

/** Client side of stage X1a: the Kettle, Juice Press and Carbonator renderers and visuals (one hook line in {@code FluidExpansion2Client}). */
public final class BreweryClient {

    private BreweryClient() {}

    /** Must run during client mod construction, before models load (the Juice Press partials are static fields). */
    public static void init(IEventBus modEventBus) {
        BrewingClient.init(modEventBus);
        JuiceClient.init(modEventBus);
        CarbonatingClient.init(modEventBus);
    }
}
