package com.more_recipes.even_more_recipes.quartz.onyx.client;

import com.more_recipes.even_more_recipes.quartz.onyx.Onyx;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Onyx stage: the Null Field Generator's shaft (a renderer without Flywheel, a visual with it). */
public final class OnyxClient {

    private OnyxClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(OnyxClient::registerRenderers);
        modEventBus.addListener(OnyxClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Onyx.NULL_FIELD_GENERATOR.type().get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(Onyx.NULL_FIELD_GENERATOR.type().get())
            .factory(ShaftVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }
}
