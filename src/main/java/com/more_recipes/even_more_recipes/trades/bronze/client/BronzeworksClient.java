package com.more_recipes.even_more_recipes.trades.bronze.client;

import com.more_recipes.even_more_recipes.trades.bronze.Bronzeworks;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the four bronze benches (mould table, camshaft, hammer wheel, jenny wheel) and the Tree Feller's shaft. */
public final class BronzeworksClient {

    public static final PartialModel MOULD = SpinningPartRenderer.partial("bell_foundry/mould");
    public static final PartialModel CAMSHAFT = SpinningPartRenderer.partial("stamp_mill/camshaft");
    public static final PartialModel HAMMER = SpinningPartRenderer.partial("riveting_bench/hammer");
    public static final PartialModel JENNY_WHEEL = SpinningPartRenderer.partial("spinning_jenny/wheel");

    private BronzeworksClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BronzeworksClient::registerRenderers);
        modEventBus.addListener(BronzeworksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Bronzeworks.BELL_FOUNDRY.type().get(), MOULD);
        SpinningPartRenderer.register(event, Bronzeworks.STAMP_MILL.type().get(), CAMSHAFT);
        SpinningPartRenderer.register(event, Bronzeworks.RIVETING_BENCH.type().get(), HAMMER);
        SpinningPartRenderer.register(event, Bronzeworks.SPINNING_JENNY.type().get(), JENNY_WHEEL);
        event.registerBlockEntityRenderer(Bronzeworks.TREE_FELLER_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Bronzeworks.BELL_FOUNDRY.type().get(), MOULD);
        SpinningPartRenderer.visual(Bronzeworks.STAMP_MILL.type().get(), CAMSHAFT);
        SpinningPartRenderer.visual(Bronzeworks.RIVETING_BENCH.type().get(), HAMMER);
        SpinningPartRenderer.visual(Bronzeworks.SPINNING_JENNY.type().get(), JENNY_WHEEL);
        event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(Bronzeworks.TREE_FELLER_BE.get())
            .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT)).apply());
    }
}
