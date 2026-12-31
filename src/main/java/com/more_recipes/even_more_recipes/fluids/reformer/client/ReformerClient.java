package com.more_recipes.even_more_recipes.fluids.reformer.client;

import com.more_recipes.even_more_recipes.fluids.reformer.Reformers;
import com.more_recipes.even_more_recipes.fluids.steelb.client.TopShaftRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for the Catalytic Reformer and its Compressed tier (top half-shaft). */
public final class ReformerClient {

    private ReformerClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ReformerClient::registerRenderers);
        modEventBus.addListener(ReformerClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Reformers.BE.get(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(Reformers.COMPRESSED_BE.get(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CATALYTIC_REFORMER.type().get(), TopShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Reformers.BE.get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Reformers.COMPRESSED_BE.get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CATALYTIC_REFORMER.type().get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
        });
    }
}
