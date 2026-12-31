package com.more_recipes.even_more_recipes.storagekit.client;

import com.more_recipes.even_more_recipes.storagekit.StorageKit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class StorageKitClient {

    private StorageKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(StorageKitClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var kit : StorageKit.showing())
            event.registerBlockEntityRenderer(kit.type(), StorageRenderer::new);
    }
}
