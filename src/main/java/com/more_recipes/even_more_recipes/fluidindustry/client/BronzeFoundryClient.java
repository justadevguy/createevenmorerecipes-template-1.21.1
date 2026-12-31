package com.more_recipes.even_more_recipes.fluidindustry.client;

import com.more_recipes.even_more_recipes.fluidindustry.foundry.BronzeFoundry;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Bronze foundry: the through shafts of the Tide Mill and Bucket Dredges. */
public final class BronzeFoundryClient {

    private BronzeFoundryClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerBlockEntityRenderer(BronzeFoundry.TIDE_MILL.type().get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(BronzeFoundry.BUCKET_DREDGE.type().get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(BronzeFoundry.COMPRESSED_BUCKET_DREDGE.type().get(), ShaftRenderer::new);
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(BronzeFoundry.TIDE_MILL.type().get())
                .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(BronzeFoundry.BUCKET_DREDGE.type().get())
                .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(BronzeFoundry.COMPRESSED_BUCKET_DREDGE.type().get())
                .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> true).apply();
        }));
    }
}
