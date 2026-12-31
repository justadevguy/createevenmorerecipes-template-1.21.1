package com.more_recipes.even_more_recipes.frontier2.fibre.client;

import com.more_recipes.even_more_recipes.frontier2.fibre.Fibre;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Retting Tank's agitator and the Spinning Wheel's wheel: partials spinning with the shaft below. */
public final class FibreClient {

    public static final PartialModel AGITATOR = SpinningPartRenderer.partial("retting_tank/agitator");
    public static final PartialModel WHEEL = SpinningPartRenderer.partial("spinning_wheel/wheel");

    private FibreClient() {}

    /** From {@code Frontier2Client.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FibreClient::registerRenderers);
        modEventBus.addListener(FibreClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Fibre.RETTING_TANK.type().get(), AGITATOR);
        SpinningPartRenderer.register(event, Fibre.SPINNING_WHEEL.type().get(), WHEEL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Fibre.RETTING_TANK.type().get(), AGITATOR);
        SpinningPartRenderer.visual(Fibre.SPINNING_WHEEL.type().get(), WHEEL);
    }
}
