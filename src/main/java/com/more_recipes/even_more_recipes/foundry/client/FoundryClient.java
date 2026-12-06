package com.more_recipes.even_more_recipes.foundry.client;

import com.more_recipes.even_more_recipes.foundry.FoundryFluids;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.client.BlastFurnaceClient;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client side of the Foundry update. Each stage adds ONE line in its own commented block (its own
 * {@code <stage>/client/} class does the work), so parallel stages only add lines.
 */
public final class FoundryClient {

    private FoundryClient() {}

    /** From the client mod constructor: partial models must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FoundryClient::registerFluids);
        // F1 Materials
        // F2 Cast Iron fluid tier
        // F3 Coke Firebox
        // F4 Decor, Skillet, Slag
        // F5 Blast Furnace
        BlastFurnaceClient.init();
        // F6 Hot Blast Stove
        // F7 Bessemer Converter
        com.more_recipes.even_more_recipes.foundry.bessemer.client.BessemerClient.init(modEventBus);
        // F8 Sand Caster
        // F9 Hardware, Casing, Dies
        com.more_recipes.even_more_recipes.foundry.casing.client.CastIronCasingClient.init(modEventBus);
        // F10 Pyrometer
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : FoundryFluids.all())
            OreProcessingClient.registerTinted(event, fluid);
    }
}
