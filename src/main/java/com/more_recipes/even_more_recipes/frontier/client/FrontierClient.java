package com.more_recipes.even_more_recipes.frontier.client;

import com.more_recipes.even_more_recipes.frontier.FrontierFluids;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client side of the Frontier update. Each stage adds ONE line in its own commented block (its own
 * {@code <stage>/client/} class does the work: partials, renderers, visuals, model swaps, screens), so parallel
 * stages only add lines.
 */
public final class FrontierClient {

    private FrontierClient() {}

    /** From the client mod constructor: partial models must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FrontierClient::registerFluids);
        // FR1 Materials
        // FR2 Jaw Crusher
        com.more_recipes.even_more_recipes.frontier.jaw_crusher.client.JawCrusherClient.init(modEventBus);
        // FR3 Debarker, Tanning Vat
        com.more_recipes.even_more_recipes.frontier.tanning.client.TanningClient.init(modEventBus);
        // FR4 Pottery Kiln
        // FR5 Horse Gin
        com.more_recipes.even_more_recipes.frontier.horse_gin.client.HorseGinClient.init(modEventBus);
        // FR6 Copper Kettle
        com.more_recipes.even_more_recipes.frontier.kettle.client.CopperKettleClient.init(modEventBus);
        // FR7 Pot Still
        // FR8 Bulk Weathering
        // FR9 Irrigation Sprinkler
        com.more_recipes.even_more_recipes.frontier.sprinkler.client.SprinklerClient.init(modEventBus);
        // FR10 Galvanizing Vat
        com.more_recipes.even_more_recipes.frontier.galvanizing.client.GalvanizingVatClient.init(modEventBus);
        // FR11 Galvanized Casing and Decor
        com.more_recipes.even_more_recipes.frontier.galvanized.client.GalvanizedCasingClient.init(modEventBus);
        // FR13 Brass Crafting Bench
        com.more_recipes.even_more_recipes.frontier.bench.client.BrassCraftingBenchClient.init(modEventBus);
        // FR14 Glassworks
        com.more_recipes.even_more_recipes.frontier.glassworks.client.GlassworksClient.init(modEventBus);
        // FR15 Brass Lathe
        com.more_recipes.even_more_recipes.frontier.lathe.client.LatheClient.init(modEventBus);
        // FR16 Storm Collector
        // FR17 Catwalks
        // FR18 Andesite Alloy Decor
        // FR19 Copper Tools
        com.more_recipes.even_more_recipes.frontier.copper_tools.client.CopperToolsClient.init(modEventBus);
        // FR20 Galvanized Item Vacuum
        // FR21 Ponder and Advancements
        // FR22 Calloy Materials
        com.more_recipes.even_more_recipes.frontier.calloy.client.CalloyCasingClient.init(modEventBus);
        // FR23 Alloy Crucible
        com.more_recipes.even_more_recipes.frontier.crucible.client.AlloyCrucibleClient.init(modEventBus);
        // FR25 Calloy Machines
        com.more_recipes.even_more_recipes.frontier.calloy_machines.client.CalloyMachinesClient.init(modEventBus);
        // Frontier + Workshop expansion (frontier2/)
        com.more_recipes.even_more_recipes.frontier2.client.Frontier2Client.init(modEventBus);
        // Trades update (trades/)
        com.more_recipes.even_more_recipes.trades.client.TradesClient.init(modEventBus);
        // Pyro (pyro/)
        com.more_recipes.even_more_recipes.pyro.client.PyroClient.init(modEventBus);
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : FrontierFluids.all())
            OreProcessingClient.registerTinted(event, fluid);
    }
}
