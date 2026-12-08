package com.more_recipes.even_more_recipes.millworks.client;

import com.more_recipes.even_more_recipes.millworks.water.fountain.client.FountainWorksClient;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of the Millworks update. Each stage adds ONE line under its own comment (its own
 * {@code <stage>/client/} class does the work: partials, renderers, visuals, screens, model swaps), so parallel stages
 * only add lines. Partial models must be created here (client construction), before models load.
 */
public final class MillworksClient {

    private MillworksClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        // M1 Steam
        com.more_recipes.even_more_recipes.millworks.steam.client.SteamWorksClient.init(modEventBus);

        // M2 Gas and Fire
        com.more_recipes.even_more_recipes.millworks.gas.client.GasWorksClient.init(modEventBus);

        // M3 Kitchen
        com.more_recipes.even_more_recipes.millworks.kitchen.client.KitchenWorksClient.init(modEventBus);

        // M4 Mills
        com.more_recipes.even_more_recipes.millworks.mills.client.MillMachinesClient.init(modEventBus);

        // M5a Water
        com.more_recipes.even_more_recipes.millworks.water.client.WaterWorksClient.init();

        // M5b Fountains
        FountainWorksClient.init(modEventBus);

        // M6a Tracks
        com.more_recipes.even_more_recipes.millworks.track.client.MillTracksClient.init(modEventBus);

        // M6b Railway
        com.more_recipes.even_more_recipes.millworks.railway.client.RailWorksClient.init(modEventBus);

        // M7a Pneumatics
        com.more_recipes.even_more_recipes.millworks.pneumatic.client.PneumaticsClient.init(modEventBus);

        // M7b Conveyance
        com.more_recipes.even_more_recipes.millworks.conveyance.client.ConveyanceClient.init(modEventBus);

        // M8 Storage
        com.more_recipes.even_more_recipes.millworks.storage.client.MillStorageClient.init(modEventBus);

        // M9 Instruments
        com.more_recipes.even_more_recipes.millworks.instruments.client.MillInstrumentsClient.init(modEventBus);

        // M10 Kinetic
        com.more_recipes.even_more_recipes.millworks.kinetic.client.MillKineticsClient.init(modEventBus);

        // M11 Fabrication routes

        // M12 Advancements

        // M13 Ponder

        // M14 Mixin hooks (Opus)

    }
}
