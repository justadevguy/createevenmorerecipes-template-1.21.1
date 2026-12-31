package com.more_recipes.even_more_recipes.trades.farm.client;

import com.more_recipes.even_more_recipes.trades.farm.Farmcraft;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the six bone and farm benches: pestle, file wheel, flail drum, chaff blade, plunger and vat stirrer. */
public final class FarmcraftClient {

    public static final PartialModel PESTLE = SpinningPartRenderer.partial("bone_mill/pestle");
    public static final PartialModel FILE = SpinningPartRenderer.partial("horners_bench/file");
    public static final PartialModel FLAIL = SpinningPartRenderer.partial("thresher/flail");
    public static final PartialModel BLADE = SpinningPartRenderer.partial("chaff_cutter/blade");
    public static final PartialModel PLUNGER = SpinningPartRenderer.partial("hay_baler/plunger");
    public static final PartialModel STIRRER = SpinningPartRenderer.partial("bronze_rendering_vat/stirrer");

    private FarmcraftClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FarmcraftClient::registerRenderers);
        modEventBus.addListener(FarmcraftClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Farmcraft.BONE_MILL.type().get(), PESTLE);
        SpinningPartRenderer.register(event, Farmcraft.HORNERS_BENCH.type().get(), FILE);
        SpinningPartRenderer.register(event, Farmcraft.THRESHER.type().get(), FLAIL);
        SpinningPartRenderer.register(event, Farmcraft.CHAFF_CUTTER.type().get(), BLADE);
        SpinningPartRenderer.register(event, Farmcraft.HAY_BALER.type().get(), PLUNGER);
        SpinningPartRenderer.register(event, Farmcraft.BRONZE_RENDERING_VAT.type().get(), STIRRER);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Farmcraft.BONE_MILL.type().get(), PESTLE);
        SpinningPartRenderer.visual(Farmcraft.HORNERS_BENCH.type().get(), FILE);
        SpinningPartRenderer.visual(Farmcraft.THRESHER.type().get(), FLAIL);
        SpinningPartRenderer.visual(Farmcraft.CHAFF_CUTTER.type().get(), BLADE);
        SpinningPartRenderer.visual(Farmcraft.HAY_BALER.type().get(), PLUNGER);
        SpinningPartRenderer.visual(Farmcraft.BRONZE_RENDERING_VAT.type().get(), STIRRER);
    }
}
