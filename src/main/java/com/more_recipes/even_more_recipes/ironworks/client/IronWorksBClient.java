package com.more_recipes.even_more_recipes.ironworks.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client aggregator for Iron Works stages I6-I9, I12-I14.
 */
public final class IronWorksBClient {

    private IronWorksBClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(IronWorksBClient::registerRenderers);
        modEventBus.addListener(IronWorksBClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
        });
    }
}
