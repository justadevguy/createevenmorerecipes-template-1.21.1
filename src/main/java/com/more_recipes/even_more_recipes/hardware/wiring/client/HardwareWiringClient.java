package com.more_recipes.even_more_recipes.hardware.wiring.client;

import com.more_recipes.even_more_recipes.hardware.wiring.HardwareWiring;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for hardware wiring renderers. */
public final class HardwareWiringClient {

    private HardwareWiringClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HardwareWiringClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HardwareWiring.WIRE_POST_BE.get(), WirePostRenderer::new);
    }
}
