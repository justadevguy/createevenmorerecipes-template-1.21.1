package com.more_recipes.even_more_recipes.maintenance.cap.client;

import com.more_recipes.even_more_recipes.maintenance.cap.CapRaisers;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of B7: the Overclock Governor's shaft (renderer + Flywheel visual), like the Kinetic Monitor's. */
public final class CapRaisersClient {

    private CapRaisersClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CapRaisersClient::registerRenderers);
        modEventBus.addListener(CapRaisersClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CapRaisers.GOVERNOR_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CapRaisers.CRYO_GOVERNOR_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var type : java.util.List.of(CapRaisers.GOVERNOR_BE, CapRaisers.CRYO_GOVERNOR_BE))
                SimpleBlockEntityVisualizer.builder(type.get())
                    .factory(SingleAxisRotatingVisual::shaft)
                    .skipVanillaRender(be -> true)
                    .apply();
        });
    }
}
