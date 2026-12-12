package com.more_recipes.even_more_recipes.industry2.client;

import com.more_recipes.even_more_recipes.industry.crucible.client.CrucibleClient;
import com.more_recipes.even_more_recipes.industry2.castiron.smelter.SmelterPots;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client setup of Industry II holder B: renderers, Flywheel visuals, partials, fluid tints. */
public final class Industry2BClient {

    private Industry2BClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(Industry2BClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // The Smelter Pot has the Steel Crucible's open vessel: the same pool of fluid.
        event.registerBlockEntityRenderer(SmelterPots.SMELTER_POT_BE.get(), CrucibleClient.CrucibleRenderer::new);
    }
}
