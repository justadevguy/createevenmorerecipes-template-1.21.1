package com.more_recipes.even_more_recipes.frontier.crucible.client;

import com.more_recipes.even_more_recipes.frontier.crucible.AlloyCrucibles;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of FR23 Alloy Crucible: spinning shaft partial and Flywheel visual. */
public final class AlloyCrucibleClient {

    public static final PartialModel SHAFT = SpinningPartRenderer.partial("alloy_crucible/shaft");

    private AlloyCrucibleClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AlloyCrucibleClient::registerRenderers);
        modEventBus.addListener(AlloyCrucibleClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, AlloyCrucibles.CRUCIBLE_BE.get(), SHAFT);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(AlloyCrucibles.CRUCIBLE_BE.get(), SHAFT);
    }
}
