package com.more_recipes.even_more_recipes.fluids.drilling.client;

import com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks;
import com.more_recipes.even_more_recipes.fluids.drilling.RotaryTableBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.client.TopShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Shafts of the Rotary Table (through, horizontal) and the Shale Shakers (top half). */
public final class DrillingClient {

    private DrillingClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(DrillingClient::registerRenderers);
        modEventBus.addListener(DrillingClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DrillingWorks.ROTARY_TABLE.type().get(), ShaftRenderer<RotaryTableBlockEntity>::new);
        event.registerBlockEntityRenderer(DrillingWorks.SHAKER.type().get(), TopShaftRenderer::new);
        event.registerBlockEntityRenderer(DrillingWorks.COMPRESSED_SHAKER.type().get(), TopShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(DrillingWorks.ROTARY_TABLE.type().get())
                .factory(ShaftVisual<RotaryTableBlockEntity>::new).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(DrillingWorks.SHAKER.type().get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(DrillingWorks.COMPRESSED_SHAKER.type().get())
                .factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
        });
    }
}
