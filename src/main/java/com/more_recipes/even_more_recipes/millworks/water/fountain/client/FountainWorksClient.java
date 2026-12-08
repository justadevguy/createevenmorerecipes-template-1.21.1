package com.more_recipes.even_more_recipes.millworks.water.fountain.client;

import com.more_recipes.even_more_recipes.millworks.water.fountain.FountainWorks;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** M5b client: the Water Propeller's blades (renderer without Flywheel, visual with it). */
public final class FountainWorksClient {

    /** The spinning blades, modelled facing south. */
    public static final PartialModel BLADES = SpinningPartRenderer.partial("water_propeller/blades");

    private FountainWorksClient() {}

    /** From {@code MillworksClient.init}, during client mod construction (before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FountainWorksClient::registerRenderers);
        modEventBus.addListener(FountainWorksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FountainWorks.WATER_PROPELLER.type().get(), WaterPropellerRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(FountainWorks.WATER_PROPELLER.type().get())
            .factory(WaterPropellerRenderer.Visual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }
}
