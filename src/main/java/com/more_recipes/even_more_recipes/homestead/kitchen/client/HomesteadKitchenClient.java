package com.more_recipes.even_more_recipes.homestead.kitchen.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HomesteadKitchenClient {

    private HomesteadKitchenClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HomesteadKitchenClient::registerRenderers);
        modEventBus.addListener(HomesteadKitchenClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HomesteadKitchen.SMOKEHOUSE.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HomesteadKitchen.COMPRESSED_SMOKEHOUSE.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(SupercompressedMachines.SMOKEHOUSE.type().get(), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(HomesteadKitchen.SMOKEHOUSE.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(HomesteadKitchen.COMPRESSED_SMOKEHOUSE.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(SupercompressedMachines.SMOKEHOUSE.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
        });
    }
}
