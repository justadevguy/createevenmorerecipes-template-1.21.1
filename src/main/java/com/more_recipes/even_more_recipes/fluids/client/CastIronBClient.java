package com.more_recipes.even_more_recipes.fluids.client;

import com.more_recipes.even_more_recipes.fluids.concrete.client.ConcreteClient;
import com.more_recipes.even_more_recipes.fluids.glass.client.GlassFurnaceClient;
import com.more_recipes.even_more_recipes.fluids.thermal_store.client.ThermalStoreClient;

import net.neoforged.bus.api.IEventBus;

/** F4b client side: one hook line in {@link FluidExpansionClient#init}. */
public final class CastIronBClient {

    private CastIronBClient() {}

    public static void init(IEventBus modEventBus) {
        GlassFurnaceClient.init(modEventBus);
        ConcreteClient.init(modEventBus);
        ThermalStoreClient.init(modEventBus);
    }
}
