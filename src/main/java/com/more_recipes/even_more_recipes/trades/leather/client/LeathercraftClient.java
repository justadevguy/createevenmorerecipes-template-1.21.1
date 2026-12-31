package com.more_recipes.even_more_recipes.trades.leather.client;

import com.more_recipes.even_more_recipes.trades.leather.Leathercraft;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the six leather and woodcraft benches: stitching awl, scraper blades, weaving withies, tufting punch, wheel and lamp shade. */
public final class LeathercraftClient {

    public static final PartialModel AWL = SpinningPartRenderer.partial("saddlers_bench/awl");
    public static final PartialModel BLADE = SpinningPartRenderer.partial("hide_scraper/blade");
    public static final PartialModel SPOKES = SpinningPartRenderer.partial("basket_weavers_bench/spokes");
    public static final PartialModel TUFTER = SpinningPartRenderer.partial("brush_maker/tufter");
    public static final PartialModel WHEEL = SpinningPartRenderer.partial("wheelwrights_bench/wheel");
    public static final PartialModel SHADE = SpinningPartRenderer.partial("lampwrights_bench/shade");

    private LeathercraftClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LeathercraftClient::registerRenderers);
        modEventBus.addListener(LeathercraftClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Leathercraft.SADDLERS_BENCH.type().get(), AWL);
        SpinningPartRenderer.register(event, Leathercraft.HIDE_SCRAPER.type().get(), BLADE);
        SpinningPartRenderer.register(event, Leathercraft.BASKET_WEAVERS_BENCH.type().get(), SPOKES);
        SpinningPartRenderer.register(event, Leathercraft.BRUSH_MAKER.type().get(), TUFTER);
        SpinningPartRenderer.register(event, Leathercraft.WHEELWRIGHTS_BENCH.type().get(), WHEEL);
        SpinningPartRenderer.register(event, Leathercraft.LAMPWRIGHTS_BENCH.type().get(), SHADE);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Leathercraft.SADDLERS_BENCH.type().get(), AWL);
        SpinningPartRenderer.visual(Leathercraft.HIDE_SCRAPER.type().get(), BLADE);
        SpinningPartRenderer.visual(Leathercraft.BASKET_WEAVERS_BENCH.type().get(), SPOKES);
        SpinningPartRenderer.visual(Leathercraft.BRUSH_MAKER.type().get(), TUFTER);
        SpinningPartRenderer.visual(Leathercraft.WHEELWRIGHTS_BENCH.type().get(), WHEEL);
        SpinningPartRenderer.visual(Leathercraft.LAMPWRIGHTS_BENCH.type().get(), SHADE);
    }
}
