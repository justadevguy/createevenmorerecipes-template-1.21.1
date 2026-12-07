package com.more_recipes.even_more_recipes.lubrication.central.client;

import com.more_recipes.even_more_recipes.lubrication.central.CentralLubricators;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Central Lubricator. Hooked into {@code LubricationClient}. */
public final class CentralLubricatorsClient {

    private CentralLubricatorsClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CentralLubricatorsClient::registerRenderers);
        modEventBus.addListener(CentralLubricatorsClient::registerVisuals);
    }

    /** The shaft through the casing, like the Lubricator's. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CentralLubricators.CENTRAL_LUBRICATOR_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(CentralLubricators.CENTRAL_LUBRICATOR_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
    }
}
