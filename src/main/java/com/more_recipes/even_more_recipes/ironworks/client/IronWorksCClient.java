package com.more_recipes.even_more_recipes.ironworks.client;

import com.more_recipes.even_more_recipes.ironworks.ponder.IronWorksPonder;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client setup for Iron Works stages I10, I15, I16, I17 (Ponder).
 */
public final class IronWorksCClient {

    private IronWorksCClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(IronWorksCClient::clientSetup);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PonderIndex.addPlugin(new IronWorksPonder()));
    }
}
