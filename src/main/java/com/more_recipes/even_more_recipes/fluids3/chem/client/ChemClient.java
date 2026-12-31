package com.more_recipes.even_more_recipes.fluids3.chem.client;

import com.more_recipes.even_more_recipes.fluids.reactor.client.ReactorClient;
import com.more_recipes.even_more_recipes.fluids3.chem.Chem;
import com.more_recipes.even_more_recipes.fluids3.chem.OzoneGeneratorBlockEntity;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of Exotic Chemistry: the Titanium Reactors' half shaft (as the Chemical Reactor's) and the Ozone Generator's shaft. */
public final class ChemClient {
    private ChemClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ChemClient::registerRenderers);
        modEventBus.addListener(ChemClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Chem.TITANIUM_REACTOR_BE.get(), ReactorClient.ReactorRenderer::new);
        event.registerBlockEntityRenderer(Chem.COMPRESSED_TITANIUM_REACTOR_BE.get(), ReactorClient.ReactorRenderer::new);
        event.registerBlockEntityRenderer(Chem.OZONE_GENERATOR.type().get(), ShaftRenderer<OzoneGeneratorBlockEntity>::new);
        event.registerBlockEntityRenderer(Chem.COMPRESSED_OZONE_GENERATOR.type().get(), ShaftRenderer<OzoneGeneratorBlockEntity>::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.OZONE_GENERATOR.type().get(), ShaftRenderer<OzoneGeneratorBlockEntity>::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Chem.TITANIUM_REACTOR_BE.get())
                .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF)).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Chem.COMPRESSED_TITANIUM_REACTOR_BE.get())
                .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF)).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Chem.OZONE_GENERATOR.type().get())
                .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(Chem.COMPRESSED_OZONE_GENERATOR.type().get())
                .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.OZONE_GENERATOR.type().get())
                .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
        });
    }
}
