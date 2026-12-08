package com.more_recipes.even_more_recipes.redstone.amalgamator.client;

import com.more_recipes.even_more_recipes.redstone.amalgamator.Amalgamators;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Amalgamator's stirrer (a shaft with paddles) spinning about the vertical axis, with Flywheel on or off. */
public final class AmalgamatorClient {

    public static final PartialModel STIRRER = SpinningPartRenderer.partial("amalgamator/stirrer");

    private AmalgamatorClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AmalgamatorClient::registerRenderers);
        modEventBus.addListener(AmalgamatorClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Amalgamators.AMALGAMATOR.type().get(), STIRRER);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Amalgamators.AMALGAMATOR.type().get(), STIRRER);
    }
}
