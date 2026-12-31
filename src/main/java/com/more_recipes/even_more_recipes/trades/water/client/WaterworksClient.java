package com.more_recipes.even_more_recipes.trades.water.client;

import com.more_recipes.even_more_recipes.trades.water.Waterworks;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the two benches (filter paddle, windlass) and the shafts of the Archimedes Screw and the Portcullis Winch. */
public final class WaterworksClient {

    public static final PartialModel PADDLE = SpinningPartRenderer.partial("sand_filter_bed/paddle");
    public static final PartialModel WINDLASS = SpinningPartRenderer.partial("boatwrights_bench/windlass");

    private WaterworksClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(WaterworksClient::registerRenderers);
        modEventBus.addListener(WaterworksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Waterworks.SAND_FILTER_BED.type().get(), PADDLE);
        SpinningPartRenderer.register(event, Waterworks.BOATWRIGHTS_BENCH.type().get(), WINDLASS);
        event.registerBlockEntityRenderer(Waterworks.ARCHIMEDES_SCREW_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(Waterworks.PORTCULLIS_WINCH_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Waterworks.SAND_FILTER_BED.type().get(), PADDLE);
        SpinningPartRenderer.visual(Waterworks.BOATWRIGHTS_BENCH.type().get(), WINDLASS);
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Waterworks.ARCHIMEDES_SCREW_BE.get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT)).apply();
            SimpleBlockEntityVisualizer.builder(Waterworks.PORTCULLIS_WINCH_BE.get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT)).apply();
        });
    }
}
