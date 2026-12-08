package com.more_recipes.even_more_recipes.fluids.reactor.client;

import com.more_recipes.even_more_recipes.fluids.reactor.ParallelReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorTiers;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** F10b client: the half shaft of the Parallel and Routed Reactors' masters (the lanes take no shaft). */
public final class ReactorTiersClient {

    private ReactorTiersClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ReactorTiersClient::registerRenderers);
        modEventBus.addListener(ReactorTiersClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ReactorTiers.PARALLEL.masterType().get(), ReactorClient.ReactorRenderer::new);
        event.registerBlockEntityRenderer(ReactorTiers.ROUTED.masterType().get(), ReactorClient.ReactorRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            visual(ReactorTiers.PARALLEL.masterType().get());
            visual(ReactorTiers.ROUTED.masterType().get());
        });
    }

    private static void visual(BlockEntityType<ParallelReactorBlockEntity> type) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF))
            .skipVanillaRender(be -> true)
            .apply();
    }
}
