package com.more_recipes.even_more_recipes.frontier.horse_gin.client;

import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGins;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Horse Gin's shaft, collar and sweep arm: a partial spinning with the shaft, plus the rope to the animal. */
public final class HorseGinClient {

    public static final PartialModel ARM = SpinningPartRenderer.partial("horse_gin/arm");

    private HorseGinClient() {}

    /** Must run during client mod construction, before models load; binds its own renderer and visual listeners. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HorseGinClient::registerRenderers);
        modEventBus.addListener(HorseGinClient::registerVisuals);
    }

    /** The arm when Flywheel is off, and the rope always. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HorseGins.HORSE_GIN_BE.get(), HorseGinRenderer::new);
        event.registerBlockEntityRenderer(HorseGins.CALLOY_HORSE_GIN_BE.get(), HorseGinRenderer::new);
        event.registerBlockEntityRenderer(HorseGins.COMPRESSED_HORSE_GIN_BE.get(), HorseGinRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.HORSE_GIN.type().get(), HorseGinRenderer::new);
    }

    /** The arm when Flywheel is on (the vanilla renderer still runs for the rope). */
    private static void registerVisuals(FMLClientSetupEvent event) {
        for (var type : java.util.List.of(HorseGins.HORSE_GIN_BE.get(),
                HorseGins.CALLOY_HORSE_GIN_BE.get(), HorseGins.COMPRESSED_HORSE_GIN_BE.get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.HORSE_GIN.type().get())) {
            SimpleBlockEntityVisualizer.builder(type)
                .factory(SingleAxisRotatingVisual.of(ARM))
                .skipVanillaRender(be -> false)
                .apply();
        }
    }
}
