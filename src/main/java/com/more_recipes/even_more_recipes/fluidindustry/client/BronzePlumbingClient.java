package com.more_recipes.even_more_recipes.fluidindustry.client;

import java.util.List;

import com.more_recipes.even_more_recipes.fluidindustry.plumbing.BronzePlumbing;
import com.more_recipes.even_more_recipes.util.BottomShaftRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of Bronze plumbing: the Strainers' shaft underneath. */
public final class BronzePlumbingClient {

    private BronzePlumbingClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            for (var strainer : List.of(BronzePlumbing.STRAINER, BronzePlumbing.COMPRESSED_STRAINER))
                event.registerBlockEntityRenderer(strainer.type().get(), BottomShaftRenderer::new);
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            for (var strainer : List.of(BronzePlumbing.STRAINER, BronzePlumbing.COMPRESSED_STRAINER))
                SimpleBlockEntityVisualizer.builder(strainer.type().get())
                    .factory(BottomShaftRenderer.visual())
                    .skipVanillaRender(be -> true)
                    .apply();
        }));
    }
}
