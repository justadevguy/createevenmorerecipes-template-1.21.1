package com.more_recipes.even_more_recipes.industry2.client;

import com.more_recipes.even_more_recipes.industry2.world.client.AsphaltPaverClient;

import net.neoforged.bus.api.IEventBus;

/** Client setup of Industry II holder C: renderers, Flywheel visuals, partials, fluid tints. */
public final class Industry2CClient {

    private Industry2CClient() {}

    public static void init(IEventBus modEventBus) {
        AsphaltPaverClient.init(modEventBus);
    }
}
