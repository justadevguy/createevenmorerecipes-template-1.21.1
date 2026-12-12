package com.more_recipes.even_more_recipes.industry2.world.client;

import com.more_recipes.even_more_recipes.industry2.world.paver.AsphaltPavers;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Asphalt Paver's shaft (Create's shaft partial, spinning on the block's rotation axis). */
public final class AsphaltPaverClient {

    private AsphaltPaverClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AsphaltPaverClient::registerRenderers);
        modEventBus.addListener(AsphaltPaverClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AsphaltPavers.ASPHALT_PAVER_BE.get(), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(AsphaltPavers.ASPHALT_PAVER_BE.get())
            .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
            .apply());
    }
}
