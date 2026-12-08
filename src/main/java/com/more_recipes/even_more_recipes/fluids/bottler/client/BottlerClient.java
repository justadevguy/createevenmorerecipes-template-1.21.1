package com.more_recipes.even_more_recipes.fluids.bottler.client;

import com.more_recipes.even_more_recipes.fluids.bottler.Bottlers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Bottling Machine's carousel: a partial spinning with the shaft below. */
public final class BottlerClient {

    public static final PartialModel CAROUSEL = SpinningPartRenderer.partial("bottling_machine/carousel");

    private BottlerClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BottlerClient::registerRenderers);
        modEventBus.addListener(BottlerClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Bottlers.BOTTLER.type().get(), CAROUSEL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Bottlers.BOTTLER.type().get(), CAROUSEL);
    }
}
