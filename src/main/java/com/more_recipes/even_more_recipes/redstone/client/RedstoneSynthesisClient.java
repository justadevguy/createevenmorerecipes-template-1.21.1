package com.more_recipes.even_more_recipes.redstone.client;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side of the Redstone Synthesis update: its fluids in their own tint (the molten one is drawn by OreProcessingClient). */
public final class RedstoneSynthesisClient {

    private RedstoneSynthesisClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(RedstoneSynthesisClient::registerFluids);
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : RedstoneSynthesis.slurries())
            OreProcessingClient.registerTinted(event, fluid);
    }
}
