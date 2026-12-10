package com.more_recipes.even_more_recipes.oilworks.client;

import com.more_recipes.even_more_recipes.oilworks.offshore.OilSkimmerBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.sources.OilSources;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of Oil Works S2: the Oil Skimmer's spinning shaft (renderer, and a Flywheel visual). */
public final class OilSourcesClient {
    private OilSourcesClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(OilSourcesClient::registerRenderers);
        modEventBus.addListener(OilSourcesClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(OilSources.OIL_SKIMMER_BE.get(), ShaftRenderer<OilSkimmerBlockEntity>::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(OilSources.OIL_SKIMMER_BE.get())
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
    }
}
