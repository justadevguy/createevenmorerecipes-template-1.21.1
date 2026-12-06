package com.more_recipes.even_more_recipes.frontier.tanning.client;

import com.more_recipes.even_more_recipes.frontier.tanning.Tanning;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Debarker's cutter head and the Tanning Vat's paddle: partials spinning with the shaft below (Create's kinetic
 * renderer when Flywheel is off, a Flywheel visual when it is on).
 */
public final class TanningClient {

    public static final PartialModel CUTTER = SpinningPartRenderer.partial("debarker/cutter");
    public static final PartialModel PADDLE = SpinningPartRenderer.partial("tanning_vat/paddle");

    private TanningClient() {}

    /** From {@code FrontierClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TanningClient::registerRenderers);
        modEventBus.addListener(TanningClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Tanning.DEBARKER.type().get(), CUTTER);
        SpinningPartRenderer.register(event, Tanning.TANNING_VAT.type().get(), PADDLE);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Tanning.DEBARKER.type().get(), CUTTER);
        SpinningPartRenderer.visual(Tanning.TANNING_VAT.type().get(), PADDLE);
    }
}
