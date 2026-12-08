package com.more_recipes.even_more_recipes.quartz.citrine.tower.client;

import com.more_recipes.even_more_recipes.quartz.citrine.tower.SolarTower;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Solar Tower: the Heliostat's mirror partial (turned by {@link HeliostatRenderer}). */
public final class SolarTowerClient {

    /** The mirror panel (frame and glass), modelled flat around y = 11.5 / 16 of the block. */
    public static final PartialModel MIRROR = SpinningPartRenderer.partial("heliostat/mirror");

    private SolarTowerClient() {}

    /** From the client mod constructor: the partial must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SolarTowerClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SolarTower.HELIOSTAT_BE.get(), HeliostatRenderer::new);
    }
}
