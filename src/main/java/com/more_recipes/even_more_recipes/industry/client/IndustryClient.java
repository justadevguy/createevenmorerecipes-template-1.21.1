package com.more_recipes.even_more_recipes.industry.client;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.industry.crucible.client.CrucibleClient;
import com.more_recipes.even_more_recipes.industry.chiller.client.ChillerClient;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client side of the Industry update. Each machine adds ONE line per method (its own {@code <machine>/client/}
 * class does the work), so parallel stages only add lines.
 */
public final class IndustryClient {

    private IndustryClient() {}

    /** From the client mod constructor: partial models must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(IndustryClient::registerFluids);
        // Stage 1: Steel Crucible, Heat Exchanger, Flare Stack
        CrucibleClient.init(modEventBus);

        // Stage 2: Distillation Column, fuels, boiler and engine boosts

        // Stage 3: Cryo Chiller, Bulk Freezing, Asphalt
        ChillerClient.init(modEventBus);

        // Stage 4: Salvager, Enchantment Extractor
        com.more_recipes.even_more_recipes.industry.salvager.client.SalvagerClient.init(modEventBus);
        com.more_recipes.even_more_recipes.industry.extractor.client.ExtractorClient.init(modEventBus);

        // Stage 5: Pressure Forge, Mechanism Fabricator
        com.more_recipes.even_more_recipes.industry.forge.client.PressureForgeClient.init(modEventBus);
        com.more_recipes.even_more_recipes.industry.fabricator.client.FabricatorClient.init(modEventBus);
    }

    /** The Industry fluids: the shared slurry textures in their own tint. */
    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : IndustryFluids.all())
            OreProcessingClient.registerTinted(event, fluid);
    }
}
