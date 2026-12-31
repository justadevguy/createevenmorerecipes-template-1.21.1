package com.more_recipes.even_more_recipes.fluids.steelb.client;

import com.more_recipes.even_more_recipes.fluids.hydrotreater.Hydrotreaters;
import com.more_recipes.even_more_recipes.fluids.polymerizer.Polymerizers;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of F5b: the spinning shaft on top of the Hydrotreater and the Polymerizer (renderer without Flywheel, visual with). */
public final class SteelBClient {

    private SteelBClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SteelBClient::registerRenderers);
        modEventBus.addListener(SteelBClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Hydrotreaters.BE.get(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(Hydrotreaters.COMPRESSED.type(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.HYDROTREATER.type().get(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(Polymerizers.BE.get(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(Polymerizers.COMPRESSED_BE.get(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.POLYMERIZER.type().get(), TopShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Hydrotreaters.BE.get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Hydrotreaters.COMPRESSED.type())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.HYDROTREATER.type().get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Polymerizers.BE.get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Polymerizers.COMPRESSED_BE.get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.POLYMERIZER.type().get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
        });
    }
}
