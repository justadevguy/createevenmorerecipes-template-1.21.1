package com.more_recipes.even_more_recipes.lubrication.client;

import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.can.client.OilCansClient;
import com.more_recipes.even_more_recipes.lubrication.central.client.CentralLubricatorsClient;
import com.more_recipes.even_more_recipes.lubrication.oiler.client.DripOilersClient;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side of the Lubrication update: each sub-system adds ONE line here (its own client class does the work). */
public final class LubricationClient {

    private LubricationClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LubricationClient::registerFluids);
        DripOilersClient.init(modEventBus);
        OilCansClient.init(modEventBus);
        CentralLubricatorsClient.init(modEventBus);
    }

    /** The fluids: the shared slurry textures in their own tint. */
    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : LubricationFluids.all())
            OreProcessingClient.registerTinted(event, fluid);
    }
}
