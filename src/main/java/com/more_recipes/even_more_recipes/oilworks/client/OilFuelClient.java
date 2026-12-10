package com.more_recipes.even_more_recipes.oilworks.client;

import com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of Oil Works S3: the Vacuum Pump's rotor, a partial spinning with the shaft below (renderer without
 * Flywheel, visual with). The partial is created here, during client mod construction, before models load.
 */
public final class OilFuelClient {

    public static final PartialModel PUMP_ROTOR = SpinningPartRenderer.partial("vacuum_pump/rotor");

    private OilFuelClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(OilFuelClient::registerRenderers);
        modEventBus.addListener(OilFuelClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Vacuums.PUMP_BE.get(), PUMP_ROTOR);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> SpinningPartRenderer.visual(Vacuums.PUMP_BE.get(), PUMP_ROTOR));
    }
}
