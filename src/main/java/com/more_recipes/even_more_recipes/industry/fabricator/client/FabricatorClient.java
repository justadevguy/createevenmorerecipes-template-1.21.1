package com.more_recipes.even_more_recipes.industry.fabricator.client;

import com.more_recipes.even_more_recipes.industry.fabricator.Fabricators;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Mechanism Fabricator's assembly arm: a partial spinning with the shaft below. */
public final class FabricatorClient {

    public static final PartialModel ARM = SpinningPartRenderer.partial("mechanism_fabricator/arm");

    private FabricatorClient() {}

    /** From the client mod constructor (via {@code IndustryClient.init}): partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FabricatorClient::registerRenderers);
        modEventBus.addListener(FabricatorClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Fabricators.FABRICATOR.type().get(), ARM);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Fabricators.FABRICATOR.type().get(), ARM);
    }
}
