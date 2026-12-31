package com.more_recipes.even_more_recipes.fluids3.earth.client;

import com.more_recipes.even_more_recipes.fluids3.earth.Water;
import com.more_recipes.even_more_recipes.fluids3.earth.water.AtmosphericWaterGeneratorBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of Earth Fluids: the Atmospheric Water Generator's spinning shaft (renderer, and a Flywheel visual). */
public final class EarthClient {
    private EarthClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(EarthClient::registerRenderers);
        modEventBus.addListener(EarthClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Water.ATMOSPHERIC_WATER_GENERATOR.type().get(),
            ShaftRenderer<AtmosphericWaterGeneratorBlockEntity>::new);
        event.registerBlockEntityRenderer(Water.COMPRESSED_ATMOSPHERIC_WATER_GENERATOR.type().get(),
            ShaftRenderer<AtmosphericWaterGeneratorBlockEntity>::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.ATMOSPHERIC_WATER_GENERATOR.type().get(),
            ShaftRenderer<AtmosphericWaterGeneratorBlockEntity>::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(Water.ATMOSPHERIC_WATER_GENERATOR.type().get())
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
        SimpleBlockEntityVisualizer.builder(Water.COMPRESSED_ATMOSPHERIC_WATER_GENERATOR.type().get())
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
        SimpleBlockEntityVisualizer.builder(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.ATMOSPHERIC_WATER_GENERATOR.type().get())
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
    }
}
