package com.more_recipes.even_more_recipes.multiblocks.client;

import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client renderer and Flywheel visual registration for the shared Grand Multiblock Kinetic Port.
 */
public final class GrandMultiblocksClient {

    private GrandMultiblocksClient() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GrandMultiblocks.KINETIC_PORT_BE.get(), ShaftRenderer::new);
    }

    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(GrandMultiblocks.KINETIC_PORT_BE.get())
            .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT))
            .apply();
    }
}
