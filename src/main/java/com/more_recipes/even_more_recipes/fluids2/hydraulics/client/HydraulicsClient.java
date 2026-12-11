package com.more_recipes.even_more_recipes.fluids2.hydraulics.client;

import com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of stage X6 (one hook line in {@code FluidExpansion2Client}): the Power Unit and Motor are casings with
 * Create's shaft through them; the Hydrostatic Press draws only its head. Hydraulic Lines and Accumulators are plain
 * block models.
 */
public final class HydraulicsClient {

    private HydraulicsClient() {}

    /** Must run during client mod construction, before models load (the press heads are static partials). */
    public static void init(IEventBus modEventBus) {
        HydraulicsPartials.init();
        modEventBus.addListener(HydraulicsClient::registerRenderers);
        modEventBus.addListener(HydraulicsClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Hydraulics.POWER_UNIT_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(Hydraulics.MOTOR_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(Hydraulics.PRESS_BE.get(), HydrostaticPressRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Hydraulics.POWER_UNIT_BE.get())
                .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Hydraulics.MOTOR_BE.get())
                .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Hydraulics.PRESS_BE.get())
                .factory(HydrostaticPressVisual::new).skipVanillaRender(be -> true).apply();
        });
    }
}
