package com.more_recipes.even_more_recipes.maintenance.client;

import com.more_recipes.even_more_recipes.maintenance.MaintenanceFluids;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side of the Maintenance update: each stage adds ONE line here (its own client class does the work). */
public final class MaintenanceClient {

    private MaintenanceClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MaintenanceClient::registerFluids);
        com.more_recipes.even_more_recipes.maintenance.cap.client.CapRaisersClient.init(modEventBus);
        com.more_recipes.even_more_recipes.maintenance.tools.client.TabletClient.init(modEventBus);
        com.more_recipes.even_more_recipes.maintenance.service.client.ServiceBaysClient.init(modEventBus);
        com.more_recipes.even_more_recipes.booster.client.BoosterClient.init(modEventBus);
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : MaintenanceFluids.all())
            OreProcessingClient.registerTinted(event, fluid);
    }
}
