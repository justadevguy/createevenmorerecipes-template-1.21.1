package com.more_recipes.even_more_recipes.fluids.lube;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client only: the bottom shaft of the Asphalt Batch Plants. */
public final class LubeClient {

    private LubeClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LubeClient::registerRenderers);
        modEventBus.addListener(LubeClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var machine : java.util.List.of(LubeWorks.BATCH_PLANT, LubeWorks.COMPRESSED_BATCH_PLANT))
            event.registerBlockEntityRenderer(machine.type().get(), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var machine : java.util.List.of(LubeWorks.BATCH_PLANT, LubeWorks.COMPRESSED_BATCH_PLANT))
                SimpleBlockEntityVisualizer.builder(machine.type().get())
                    .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT)).apply();
        });
    }
}
