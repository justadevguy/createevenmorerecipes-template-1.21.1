package com.more_recipes.even_more_recipes.homestead.dairy.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HomesteadDairyClient {

    private HomesteadDairyClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HomesteadDairyClient::registerRenderers);
        modEventBus.addListener(HomesteadDairyClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HomesteadDairy.DAIRY_CHURN.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HomesteadDairy.COMPRESSED_DAIRY_CHURN.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(SupercompressedMachines.DAIRY_CHURN.type().get(), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(HomesteadDairy.DAIRY_CHURN.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(HomesteadDairy.COMPRESSED_DAIRY_CHURN.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(SupercompressedMachines.DAIRY_CHURN.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
        });
    }
}
