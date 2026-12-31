package com.more_recipes.even_more_recipes.fluids3.client;

import net.neoforged.bus.api.IEventBus;

/** Client side of Fluid Expansion III; one line per chat client class in {@link #init}. */
public final class FluidExpansion3Client {
    private FluidExpansion3Client() {}

    public static void init(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.fluids3.earth.client.EarthClient.init(modEventBus); // chat 1
        com.more_recipes.even_more_recipes.fluids3.chem.client.ChemClient.init(modEventBus); // chat 2
        com.more_recipes.even_more_recipes.fluids3.power.client.PowerClient.init(modEventBus); // chat 3
    }
}
