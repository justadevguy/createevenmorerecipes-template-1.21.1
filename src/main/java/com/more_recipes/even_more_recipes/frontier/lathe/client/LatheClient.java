package com.more_recipes.even_more_recipes.frontier.lathe.client;

import com.more_recipes.even_more_recipes.frontier.lathe.Lathes;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Brass Lathe's chuck (spindle, chuck jaws and the wood blank): a partial spinning with the shaft below. */
public final class LatheClient {

    public static final PartialModel CHUCK = SpinningPartRenderer.partial("brass_lathe/chuck");

    private LatheClient() {}

    /** Must run during client mod construction, before models load; binds its own renderer and visual listeners. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LatheClient::registerRenderers);
        modEventBus.addListener(LatheClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Lathes.LATHE.type().get(), CHUCK);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Lathes.LATHE.type().get(), CHUCK);
    }
}
