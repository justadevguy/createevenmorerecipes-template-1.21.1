package com.more_recipes.even_more_recipes.gasworks.client;

import com.more_recipes.even_more_recipes.gasworks.Gasworks;
import com.more_recipes.even_more_recipes.gasworks.acetylene.Acetylene;
import com.more_recipes.even_more_recipes.gemworks.client.GemworksClient;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The boosters' spinning shaft, and the shaft stubs on the Carbide Furnace and Acetylene Generator. */
public final class GasworksClient {

    public static final PartialModel CARBIDE_STUB = SpinningPartRenderer.partial("carbide_furnace/stub");
    public static final PartialModel GENERATOR_STUB = SpinningPartRenderer.partial("acetylene_generator/stub");

    private GasworksClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GasworksClient::registerRenderers);
        modEventBus.addListener(GasworksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Gasworks.BOOSTER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(Acetylene.CARBIDE_FURNACE.type().get(),
            context -> new GemworksClient.Renderer<>(context, CARBIDE_STUB));
        event.registerBlockEntityRenderer(Acetylene.GENERATOR.type().get(),
            context -> new GemworksClient.Renderer<>(context, GENERATOR_STUB));
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Gasworks.BOOSTER_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(Acetylene.CARBIDE_FURNACE.type().get())
                .factory(SingleAxisRotatingVisual.of(CARBIDE_STUB))
                .skipVanillaRender(be -> false)
                .apply();
            SimpleBlockEntityVisualizer.builder(Acetylene.GENERATOR.type().get())
                .factory(SingleAxisRotatingVisual.of(GENERATOR_STUB))
                .skipVanillaRender(be -> false)
                .apply();
        });
    }
}
