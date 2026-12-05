package com.more_recipes.even_more_recipes.industry.chiller.client;

import com.more_recipes.even_more_recipes.industry.chiller.Chillers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Cryo Chiller's impeller: a partial spinning with the shaft below. */
public final class ChillerClient {

    public static final PartialModel IMPELLER = SpinningPartRenderer.partial("cryo_chiller/impeller");

    private ChillerClient() {}

    /** From the client mod constructor (via {@code IndustryClient.init}): partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ChillerClient::registerRenderers);
        modEventBus.addListener(ChillerClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Chillers.CHILLER.type().get(), IMPELLER);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Chillers.CHILLER.type().get(), IMPELLER);
    }
}
