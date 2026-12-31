package com.more_recipes.even_more_recipes.workshop.client;

import com.more_recipes.even_more_recipes.workshop.gravel.client.GravelSupplyClient;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.loom.client.LoomClient;
import com.more_recipes.even_more_recipes.workshop.meshes.client.MeshUpkeepClient;
import com.more_recipes.even_more_recipes.workshop.bellows.client.BellowsClient;
import com.more_recipes.even_more_recipes.workshop.composter.client.ComposterClient;
import com.more_recipes.even_more_recipes.workshop.fisher.client.FisherClient;
import com.more_recipes.even_more_recipes.workshop.coke_oven.client.CokeOvenClient;
import com.more_recipes.even_more_recipes.workshop.honey.client.HoneyClient;
import com.more_recipes.even_more_recipes.workshop.oil_press.client.OilPressClient;
import com.more_recipes.even_more_recipes.workshop.sifter.client.SifterClient;
import com.more_recipes.even_more_recipes.workshop.vacuum.client.VacuumClient;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.client.TripHammerClient;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.client.HammerTiersClient;
import com.more_recipes.even_more_recipes.workshop.grinding.client.GrindingClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import com.more_recipes.even_more_recipes.workshop.screening.client.ScreeningClient;

/**
 * Client side of the Workshop update. Each machine adds ONE line per method (its own {@code <machine>/client/}
 * class does the work), so parallel stages only add lines.
 */
public final class WorkshopClient {

    private WorkshopClient() {}

    /** From the client mod constructor: partial models must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(WorkshopClient::registerFluids);
        modEventBus.addListener(WorkshopClient::registerRenderers);
        modEventBus.addListener(WorkshopClient::registerVisuals);
        OilPressClient.init();
        SifterClient.init();
        LoomClient.init();
        MeshUpkeepClient.init();
        ScreeningClient.init();
        GravelSupplyClient.init();
        BellowsClient.init();
        HoneyClient.init();
        VacuumClient.init();
        TripHammerClient.init();
        ComposterClient.init();
        FisherClient.init();
        CokeOvenClient.init();
        GrindingClient.init();
        HammerTiersClient.init();
    }

    /** The Workshop fluids: the shared slurry textures in their own tint. */
    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : WorkshopFluids.all())
            OreProcessingClient.registerTinted(event, fluid);
    }

    /** Moving parts when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        OilPressClient.registerRenderers(event);
        SifterClient.registerRenderers(event);
        LoomClient.registerRenderers(event);
        MeshUpkeepClient.registerRenderers(event);
        ScreeningClient.registerRenderers(event);
        GravelSupplyClient.registerRenderers(event);
        BellowsClient.registerRenderers(event);
        HoneyClient.registerRenderers(event);
        VacuumClient.registerRenderers(event);
        TripHammerClient.registerRenderers(event);
        ComposterClient.registerRenderers(event);
        FisherClient.registerRenderers(event);
        CokeOvenClient.registerRenderers(event);
        HammerTiersClient.registerRenderers(event);
    }

    /** Moving parts when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        OilPressClient.registerVisuals();
        SifterClient.registerVisuals();
        LoomClient.registerVisuals();
        MeshUpkeepClient.registerVisuals();
        ScreeningClient.registerVisuals();
        GravelSupplyClient.registerVisuals();
        BellowsClient.registerVisuals();
        HoneyClient.registerVisuals();
        VacuumClient.registerVisuals();
        TripHammerClient.registerVisuals();
        ComposterClient.registerVisuals();
        FisherClient.registerVisuals();
        CokeOvenClient.registerVisuals();
        HammerTiersClient.registerVisuals();
    }
}
