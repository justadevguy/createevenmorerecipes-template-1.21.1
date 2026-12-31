package com.more_recipes.even_more_recipes.areakit.client;

import com.more_recipes.even_more_recipes.areakit.AreaKit;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class AreaKitClient {

    private AreaKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AreaKitClient::registerRenderers);
        modEventBus.addListener(AreaKitClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var kit : AreaKit.turning())
            event.registerBlockEntityRenderer(kit.type(), BackShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var kit : AreaKit.turning())
                SimpleBlockEntityVisualizer.builder(kit.type()).factory(BackShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
        });
    }
}
