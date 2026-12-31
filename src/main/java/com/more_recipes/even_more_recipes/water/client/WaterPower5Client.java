package com.more_recipes.even_more_recipes.water.client;

import com.more_recipes.even_more_recipes.water.WaterPower5;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class WaterPower5Client {

    private WaterPower5Client() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            for (var machine : WaterPower5.CHAIN_PUMP.machines())
                event.registerBlockEntityRenderer(machine.type().get(), ShaftRenderer::new);
        });
        modEventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() -> {
            for (var machine : WaterPower5.CHAIN_PUMP.machines())
                SimpleBlockEntityVisualizer.builder(machine.type().get()).factory((ctx, be, tick) -> new SingleAxisRotatingVisual<>(ctx, be, tick, Models.partial(AllPartialModels.SHAFT))).apply();
        }));
    }
}
