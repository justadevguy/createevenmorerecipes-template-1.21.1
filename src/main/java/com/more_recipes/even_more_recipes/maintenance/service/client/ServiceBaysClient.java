package com.more_recipes.even_more_recipes.maintenance.service.client;

import com.more_recipes.even_more_recipes.maintenance.service.ServiceBays;
import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3b;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of B8b: the Service Bays' shaft (renderer + Flywheel visual) and the Service Gauge's value boxes. */
public final class ServiceBaysClient {

    private ServiceBaysClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ServiceBaysClient::registerRenderers);
        modEventBus.addListener(ServiceBaysClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ServiceBays.SERVICE_BAY_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(ServiceBays.COMPRESSED_SERVICE_BAY_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(SupercompressedMachines3b.SERVICE_BAY.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(ServiceBays.SERVICE_GAUGE_BE.get(), SmartBlockEntityRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var type : java.util.List.of(ServiceBays.SERVICE_BAY_BE, ServiceBays.COMPRESSED_SERVICE_BAY_BE,
                SupercompressedMachines3b.SERVICE_BAY.type()))
                SimpleBlockEntityVisualizer.builder(type.get())
                    .factory(SingleAxisRotatingVisual::shaft)
                    .skipVanillaRender(be -> true)
                    .apply();
        });
    }
}
