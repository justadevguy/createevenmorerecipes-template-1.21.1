package com.more_recipes.even_more_recipes.trades.client;

import net.neoforged.bus.api.IEventBus;

/** Client side of the Trades update: one line per chat sub-holder. */
public final class TradesClient {

    private TradesClient() {}

    /** From {@code FrontierClient.init}, during client mod construction. */
    public static void init(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.trades.fibre.client.FibrecraftClient.init(modEventBus); // chat 1
        com.more_recipes.even_more_recipes.trades.leather.client.LeathercraftClient.init(modEventBus); // chat 2
        com.more_recipes.even_more_recipes.trades.clay.client.ClaycraftClient.init(modEventBus); // chat 3
        com.more_recipes.even_more_recipes.trades.farm.client.FarmcraftClient.init(modEventBus); // chat 4
        com.more_recipes.even_more_recipes.trades.forage.client.ForagecraftClient.init(modEventBus); // chat 5
        com.more_recipes.even_more_recipes.trades.crafts.client.HandicraftsClient.init(modEventBus); // chat 6
        com.more_recipes.even_more_recipes.trades.water.client.WaterworksClient.init(modEventBus); // chat 7
        com.more_recipes.even_more_recipes.trades.fine.client.FinecraftClient.init(modEventBus); // chat 8
        com.more_recipes.even_more_recipes.trades.bronze.client.BronzeworksClient.init(modEventBus); // chat 9
        com.more_recipes.even_more_recipes.trades.late.client.LatecraftClient.init(modEventBus); // chat 10
        com.more_recipes.even_more_recipes.trades.tiers.client.TradeTiersClient.init(modEventBus); // chat 11
    }
}
