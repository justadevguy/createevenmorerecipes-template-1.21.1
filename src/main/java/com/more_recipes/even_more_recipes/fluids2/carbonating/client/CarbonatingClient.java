package com.more_recipes.even_more_recipes.fluids2.carbonating.client;

import com.more_recipes.even_more_recipes.fluids2.brewing.client.BrewingClient;
import com.more_recipes.even_more_recipes.fluids2.carbonating.Carbonating;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Carbonator's shaft (the Kettle's renderer and visual). */
public final class CarbonatingClient {

    private CarbonatingClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CarbonatingClient::registerRenderers);
        modEventBus.addListener(CarbonatingClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        BrewingClient.registerRenderer(event, Carbonating.CARBONATOR_BE.get());
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> BrewingClient.visual(Carbonating.CARBONATOR_BE.get()));
    }
}
