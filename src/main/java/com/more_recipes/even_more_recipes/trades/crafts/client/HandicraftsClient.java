package com.more_recipes.even_more_recipes.trades.crafts.client;

import com.more_recipes.even_more_recipes.trades.crafts.Handicrafts;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the six craft benches (dipping rack, press screw, tincture screw, grindstone, scribe's wheel, escapement) and the timer's shaft. */
public final class HandicraftsClient {

    public static final PartialModel RACK = SpinningPartRenderer.partial("candle_dipper/rack");
    public static final PartialModel SCREW = SpinningPartRenderer.partial("wax_press/screw");
    public static final PartialModel TINCTURE_SCREW = SpinningPartRenderer.partial("tincture_press/screw");
    public static final PartialModel STONE = SpinningPartRenderer.partial("toolwrights_bench/stone");
    public static final PartialModel WHEEL = SpinningPartRenderer.partial("scribes_desk/wheel");
    public static final PartialModel ESCAPEMENT = SpinningPartRenderer.partial("watchmakers_bench/escapement");

    private HandicraftsClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HandicraftsClient::registerRenderers);
        modEventBus.addListener(HandicraftsClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Handicrafts.CANDLE_DIPPER.type().get(), RACK);
        SpinningPartRenderer.register(event, Handicrafts.WAX_PRESS.type().get(), SCREW);
        SpinningPartRenderer.register(event, Handicrafts.TINCTURE_PRESS.type().get(), TINCTURE_SCREW);
        SpinningPartRenderer.register(event, Handicrafts.TOOLWRIGHTS_BENCH.type().get(), STONE);
        SpinningPartRenderer.register(event, Handicrafts.SCRIBES_DESK.type().get(), WHEEL);
        SpinningPartRenderer.register(event, Handicrafts.WATCHMAKERS_BENCH.type().get(), ESCAPEMENT);
        event.registerBlockEntityRenderer(Handicrafts.CLOCKWORK_TIMER_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Handicrafts.CANDLE_DIPPER.type().get(), RACK);
        SpinningPartRenderer.visual(Handicrafts.WAX_PRESS.type().get(), SCREW);
        SpinningPartRenderer.visual(Handicrafts.TINCTURE_PRESS.type().get(), TINCTURE_SCREW);
        SpinningPartRenderer.visual(Handicrafts.TOOLWRIGHTS_BENCH.type().get(), STONE);
        SpinningPartRenderer.visual(Handicrafts.SCRIBES_DESK.type().get(), WHEEL);
        SpinningPartRenderer.visual(Handicrafts.WATCHMAKERS_BENCH.type().get(), ESCAPEMENT);
        event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(Handicrafts.CLOCKWORK_TIMER_BE.get())
            .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT)).apply());
    }
}
