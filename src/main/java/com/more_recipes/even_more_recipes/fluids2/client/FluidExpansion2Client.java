package com.more_recipes.even_more_recipes.fluids2.client;

import net.neoforged.bus.api.IEventBus;

/** Client side of Fluid Expansion II; one line per stage client class in {@link #init}. */
public final class FluidExpansion2Client {
    private FluidExpansion2Client() {}

    public static void init(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.fluids2.brewing.client.BreweryClient.init(modEventBus); // X1a
        com.more_recipes.even_more_recipes.fluids2.polymers.client.PolymersClient.init(modEventBus); // X2
        com.more_recipes.even_more_recipes.fluids2.alchemy.client.AlchemyClient.init(modEventBus); // X5
        com.more_recipes.even_more_recipes.fluids2.floodlight.client.FloodlightClient.init(modEventBus); // X3
        com.more_recipes.even_more_recipes.fluids2.hydraulics.client.HydraulicsClient.init(modEventBus); // X6
        com.more_recipes.even_more_recipes.fluids2.agro.client.AgroClient.init(modEventBus); // X4
        // one line per stage: XxxClient.init(modEventBus);
    }
}
