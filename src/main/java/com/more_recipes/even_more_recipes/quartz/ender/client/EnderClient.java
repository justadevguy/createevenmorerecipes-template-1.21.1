package com.more_recipes.even_more_recipes.quartz.ender.client;

import com.more_recipes.even_more_recipes.quartz.ender.Ender;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Ender Relay's half shaft at its back: a renderer when Flywheel is off, a visual when it is on. */
public final class EnderClient {
    private EnderClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(EnderClient::registerRenderers);
        modEventBus.addListener(EnderClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Ender.RELAY.type().get(), BackShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(Ender.RELAY.type().get())
            .factory(BackShaftRenderer.visual())
            .skipVanillaRender(be -> true)
            .apply();
    }
}
