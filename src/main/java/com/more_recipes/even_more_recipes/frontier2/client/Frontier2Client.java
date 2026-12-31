package com.more_recipes.even_more_recipes.frontier2.client;

import net.neoforged.bus.api.IEventBus;

/** Client side of the Frontier + Workshop expansion: one line per chat sub-holder. */
public final class Frontier2Client {

    private Frontier2Client() {}

    /** From {@code FrontierClient.init}, during client mod construction. */
    public static void init(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.frontier2.fibre.client.FibreClient.init(modEventBus); // chat 1
        com.more_recipes.even_more_recipes.frontier2.textile.client.TextileClient.init(modEventBus); // chat 2
        com.more_recipes.even_more_recipes.frontier2.gear.client.GearClient.init(modEventBus); // chat 3
        com.more_recipes.even_more_recipes.frontier2.wood.client.WoodworksClient.init(modEventBus); // chat 4
        com.more_recipes.even_more_recipes.frontier2.tiers.client.TiersClient.init(modEventBus); // chat 6
    }
}
