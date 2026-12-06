package com.more_recipes.even_more_recipes.infrastructure.client;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of the Infrastructure update. Each stage adds ONE line under its own comment (its own
 * {@code <stage>/client/} class does the work: partials, renderers, visuals, model swaps), so parallel stages only add
 * lines.
 */
public final class InfrastructureClient {

    private InfrastructureClient() {}

    /** From the client mod constructor: partial models must exist before models load. */
    public static void init(IEventBus modEventBus) {
        // I1 Bronze Casing
        com.more_recipes.even_more_recipes.infrastructure.casing.client.BronzeCasingClient.init(modEventBus);

        // I2 Fluid Instruments

        // I3 Water Devices

        // I4 Signals
        com.more_recipes.even_more_recipes.infrastructure.signals.client.SignalsClient.init(modEventBus);

        // I5 Cast Iron Utilities

        // I6 Heavy Steel
        com.more_recipes.even_more_recipes.infrastructure.heavy.client.HeavySteelClient.init(modEventBus);

        // I7 Storage
        com.more_recipes.even_more_recipes.infrastructure.storage.client.StorageClient.init();

        // I8 Smokestacks

        // I9 Classic Decor (Bronze, Cast Iron)

        // I10 Modern Decor (Steel, paint)

        // I11 Fabrication routes

        // I12 Advancements

        // I13 Ponder

        // I14 Mixin hooks (Opus)

    }
}
