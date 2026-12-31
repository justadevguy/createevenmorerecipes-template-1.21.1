package com.more_recipes.even_more_recipes.homestead.prospecting.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HomesteadProspectingClient {

    private HomesteadProspectingClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HomesteadProspectingClient::registerRenderers);
        modEventBus.addListener(HomesteadProspectingClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HomesteadProspecting.SLUICE_BOX.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HomesteadProspecting.COMPRESSED_SLUICE_BOX.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(SupercompressedMachines.SLUICE_BOX.type().get(), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(HomesteadProspecting.SLUICE_BOX.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(HomesteadProspecting.COMPRESSED_SLUICE_BOX.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
            SimpleBlockEntityVisualizer.builder(SupercompressedMachines.SLUICE_BOX.type().get())
                .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
                .apply();
        });
    }
}
