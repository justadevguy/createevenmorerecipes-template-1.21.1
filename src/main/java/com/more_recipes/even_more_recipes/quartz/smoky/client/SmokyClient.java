package com.more_recipes.even_more_recipes.quartz.smoky.client;

import com.more_recipes.even_more_recipes.quartz.smoky.SmokyQuartz;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Smoky stage: the Thermocouple's back shaft (a visual with Flywheel, a renderer without). */
public final class SmokyClient {

    private SmokyClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SmokyClient::registerRenderers);
        modEventBus.addListener(SmokyClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SmokyQuartz.THERMOCOUPLE.type().get(), BackShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(SmokyQuartz.THERMOCOUPLE.type().get())
            .factory(BackShaftRenderer.visual())
            .skipVanillaRender(be -> true)
            .apply();
    }
}
