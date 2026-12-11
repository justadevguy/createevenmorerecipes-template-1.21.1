package com.more_recipes.even_more_recipes.homestead.kinetics.client;

import com.more_recipes.even_more_recipes.homestead.kinetics.HomesteadKinetics;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HomesteadKineticsClient {

    private HomesteadKineticsClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HomesteadKineticsClient::registerRenderers);
        modEventBus.addListener(HomesteadKineticsClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HomesteadKinetics.COUNTERWEIGHT_WINCH_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HomesteadKinetics.UNDERSHOT_PADDLE_WHEEL_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HomesteadKinetics.ROPE_DRIVE_PULLEY_BE.get(), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(HomesteadKinetics.COUNTERWEIGHT_WINCH_BE.get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(HomesteadKinetics.UNDERSHOT_PADDLE_WHEEL_BE.get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(HomesteadKinetics.ROPE_DRIVE_PULLEY_BE.get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
        });
    }
}
