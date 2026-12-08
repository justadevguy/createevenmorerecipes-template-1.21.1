package com.more_recipes.even_more_recipes.quartz.verdant.client;

import com.more_recipes.even_more_recipes.quartz.verdant.Verdant;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Greenhouse Controller's half shaft at its back: a renderer when Flywheel is off, a visual when it is on. */
public final class VerdantClient {
    private VerdantClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(VerdantClient::registerRenderers);
        modEventBus.addListener(VerdantClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Verdant.GREENHOUSE.type().get(), BackShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(Verdant.GREENHOUSE.type().get())
            .factory(BackShaftRenderer.visual())
            .skipVanillaRender(be -> true)
            .apply();
    }
}
