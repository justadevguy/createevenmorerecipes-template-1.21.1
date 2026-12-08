package com.more_recipes.even_more_recipes.quartz.client;

import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;
import com.more_recipes.even_more_recipes.quartz.Quartz;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client side of the Quartz update: Quartz Solution is drawn with the slurry textures in its tint. Molten Quartz
 * needs nothing here: {@code OreProcessing.molten} adds it to the molten fluids that {@code OreProcessingClient}
 * already draws with the molten textures.
 */
public final class QuartzClient {
    private QuartzClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(QuartzClient::registerClientExtensions);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        OreProcessingClient.registerTinted(event, Quartz.QUARTZ_SOLUTION);
    }
}
