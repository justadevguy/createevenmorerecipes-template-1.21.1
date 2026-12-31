package com.more_recipes.even_more_recipes.workshop.client;

import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import com.more_recipes.even_more_recipes.workshop.generator.GeneratorKit;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The back shaft of every {@link GeneratorKit} block. */
public final class GeneratorKitClient {

    private GeneratorKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GeneratorKitClient::registerRenderers);
        modEventBus.addListener(GeneratorKitClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (GeneratorKit.Entry entry : GeneratorKit.all())
            event.registerBlockEntityRenderer(entry.kit().type(), BackShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (GeneratorKit.Entry entry : GeneratorKit.all())
                SimpleBlockEntityVisualizer.builder(entry.kit().type()).factory(BackShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
        });
    }
}
