package com.more_recipes.even_more_recipes.blazesteel.client;

import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Molten Blaze rendering: the slurry textures in an orange tint. */
public final class BlazesteelClient {
    private BlazesteelClient() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterClientExtensionsEvent event) ->
            OreProcessingClient.registerTinted(event, Blazesteel.MOLTEN_BLAZE));
    }
}
