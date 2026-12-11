package com.more_recipes.even_more_recipes.fluids2.floodlight.client;

import com.more_recipes.even_more_recipes.fluids2.floodlight.Floodlights;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Xenon Floodlight (Fluid Expansion II X3): the beam renderer. One hook line in {@code FluidExpansion2Client}. */
public final class FloodlightClient {

    private FloodlightClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FloodlightClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Floodlights.FLOODLIGHT_BE.get(), FloodlightRenderer::new);
    }
}
