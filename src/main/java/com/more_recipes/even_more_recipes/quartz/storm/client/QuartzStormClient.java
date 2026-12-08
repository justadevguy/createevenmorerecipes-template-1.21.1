package com.more_recipes.even_more_recipes.quartz.storm.client;

import com.more_recipes.even_more_recipes.quartz.storm.QuartzStorm;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the Storm machines: all three are casings with Create's shaft running through them, drawn by a
 * Flywheel visual (or the shaft renderer when Flywheel is off).
 */
public final class QuartzStormClient {
    private QuartzStormClient() {}

    /** Fallback rendering, used when Flywheel instancing is turned off. */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(QuartzStorm.PIEZO_GENERATOR_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(QuartzStorm.TESLA_COIL_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(QuartzStorm.STORM_ENGINE_BE.get(), ShaftRenderer::new);
    }

    /** Called from the FMLClientSetupEvent handler. */
    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(QuartzStorm.PIEZO_GENERATOR_BE.get())
            .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
        SimpleBlockEntityVisualizer.builder(QuartzStorm.TESLA_COIL_BE.get())
            .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
        SimpleBlockEntityVisualizer.builder(QuartzStorm.STORM_ENGINE_BE.get())
            .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
    }
}
