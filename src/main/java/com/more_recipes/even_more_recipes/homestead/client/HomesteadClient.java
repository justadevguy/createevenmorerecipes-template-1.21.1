package com.more_recipes.even_more_recipes.homestead.client;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of the Homestead & Frontier Expansion.
 */
public final class HomesteadClient {

    private HomesteadClient() {}

    public static void init(IEventBus modEventBus) {
        // H2 Rustic Kinetics
        com.more_recipes.even_more_recipes.homestead.kinetics.client.HomesteadKineticsClient.init(modEventBus);
        // H3 Prospecting & Panning
        com.more_recipes.even_more_recipes.homestead.prospecting.client.HomesteadProspectingClient.init(modEventBus);
        // H4 Early Blasting & Rail Transport
        com.more_recipes.even_more_recipes.homestead.mining.client.HomesteadMiningClient.init(modEventBus);
        // H5 Field Kitchen & Preservation
        com.more_recipes.even_more_recipes.homestead.kitchen.client.HomesteadKitchenClient.init(modEventBus);
        // H6 Dairy & Solar Salt
        com.more_recipes.even_more_recipes.homestead.dairy.client.HomesteadDairyClient.init(modEventBus);
        // H7 Herbalism & Tool Maintenance
        com.more_recipes.even_more_recipes.homestead.herbalism.client.HomesteadHerbalismClient.init(modEventBus);
        // H8 Outpost Storage & Fluids
        // H9 Frontier Traversal
        com.more_recipes.even_more_recipes.homestead.traversal.client.HomesteadTraversalClient.init(modEventBus);
        // H10 Lighting & Signal Flares
        // H11 Homestead Architecture & Decor
        // H12 Surveyor's Kit
        // H13 Ponder
    }
}
