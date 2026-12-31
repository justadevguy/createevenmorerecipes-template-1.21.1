package com.more_recipes.even_more_recipes.trades.fibre.client;

import com.more_recipes.even_more_recipes.trades.fibre.Fibrecraft;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the six fibre benches: card drum, fulling stocks, knitting needles, dye paddle, sail needle and net shuttle. */
public final class FibrecraftClient {

    public static final PartialModel DRUM = SpinningPartRenderer.partial("wool_carder/drum");
    public static final PartialModel STOCKS = SpinningPartRenderer.partial("fulling_mill/stocks");
    public static final PartialModel NEEDLES = SpinningPartRenderer.partial("knitting_frame/needles");
    public static final PartialModel PADDLE = SpinningPartRenderer.partial("dye_trough/paddle");
    public static final PartialModel REEL = SpinningPartRenderer.partial("sailmakers_bench/reel");
    public static final PartialModel SHUTTLE = SpinningPartRenderer.partial("net_maker/shuttle");

    private FibrecraftClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FibrecraftClient::registerRenderers);
        modEventBus.addListener(FibrecraftClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Fibrecraft.WOOL_CARDER.type().get(), DRUM);
        SpinningPartRenderer.register(event, Fibrecraft.FULLING_MILL.type().get(), STOCKS);
        SpinningPartRenderer.register(event, Fibrecraft.KNITTING_FRAME.type().get(), NEEDLES);
        SpinningPartRenderer.register(event, Fibrecraft.DYE_TROUGH.type().get(), PADDLE);
        SpinningPartRenderer.register(event, Fibrecraft.SAILMAKERS_BENCH.type().get(), REEL);
        SpinningPartRenderer.register(event, Fibrecraft.NET_MAKER.type().get(), SHUTTLE);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Fibrecraft.WOOL_CARDER.type().get(), DRUM);
        SpinningPartRenderer.visual(Fibrecraft.FULLING_MILL.type().get(), STOCKS);
        SpinningPartRenderer.visual(Fibrecraft.KNITTING_FRAME.type().get(), NEEDLES);
        SpinningPartRenderer.visual(Fibrecraft.DYE_TROUGH.type().get(), PADDLE);
        SpinningPartRenderer.visual(Fibrecraft.SAILMAKERS_BENCH.type().get(), REEL);
        SpinningPartRenderer.visual(Fibrecraft.NET_MAKER.type().get(), SHUTTLE);
    }
}
