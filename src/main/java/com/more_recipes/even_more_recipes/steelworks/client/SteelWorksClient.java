package com.more_recipes.even_more_recipes.steelworks.client;

import com.more_recipes.even_more_recipes.steelworks.ponder.SteelWorksPonder;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-side initialization for Steel Works.
 */
public final class SteelWorksClient {
    private SteelWorksClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SteelWorksClient::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PonderIndex.addPlugin(new SteelWorksPonder()));
    }
}
