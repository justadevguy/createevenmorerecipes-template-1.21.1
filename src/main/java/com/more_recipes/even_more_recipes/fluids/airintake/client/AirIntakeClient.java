package com.more_recipes.even_more_recipes.fluids.airintake.client;

import com.more_recipes.even_more_recipes.fluids.airintake.AirIntakeBlockEntity;
import com.more_recipes.even_more_recipes.fluids.airintake.AirIntakes;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Air Intake: the shaft stub on its back (renderer without Flywheel, visual with). */
public final class AirIntakeClient {

    private AirIntakeClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AirIntakeClient::registerRenderers);
        modEventBus.addListener(AirIntakeClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AirIntakes.INTAKE.type().get(), BackShaftRenderer<AirIntakeBlockEntity>::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(AirIntakes.INTAKE.type().get())
            .factory(BackShaftRenderer.<AirIntakeBlockEntity>visual())
            .skipVanillaRender(be -> true)
            .apply());
    }
}
