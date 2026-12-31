package com.more_recipes.even_more_recipes.booster.client;

import com.more_recipes.even_more_recipes.booster.BoosterFluids;
import com.more_recipes.even_more_recipes.booster.Boosters;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side of the Booster Fluids update: fluid tints, the Booster Bay's shaft (called from {@code MaintenanceClient}). */
public final class BoosterClient {

    private BoosterClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BoosterClient::registerFluids);
        modEventBus.addListener(BoosterClient::registerRenderers);
        modEventBus.addListener(BoosterClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Boosters.BOOSTER_BAY_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(Boosters.BOOSTER_BAY_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply());
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : BoosterFluids.all())
            OreProcessingClient.registerTinted(event, fluid);
    }
}
