package com.more_recipes.even_more_recipes.homestead.herbalism.client;

import com.more_recipes.even_more_recipes.homestead.herbalism.HomesteadHerbalism;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HomesteadHerbalismClient {

    private HomesteadHerbalismClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HomesteadHerbalismClient::registerRenderers);
        modEventBus.addListener(HomesteadHerbalismClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HomesteadHerbalism.WHETSTONE_BENCH_BE.get(), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(HomesteadHerbalism.WHETSTONE_BENCH_BE.get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
        });
    }
}
