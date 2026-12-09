package com.more_recipes.even_more_recipes.fluids.hose.client;

import com.more_recipes.even_more_recipes.fluids.hose.Hoses;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Hose Reel: the sagging hose renderer. */
public final class HoseClient {
    private HoseClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HoseClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Hoses.REEL_TYPE.get(), HoseReelRenderer::new);
    }
}
