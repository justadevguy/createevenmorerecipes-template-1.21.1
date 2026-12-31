package com.more_recipes.even_more_recipes.linkkit.client;

import com.more_recipes.even_more_recipes.linkkit.LinkKit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class LinkKitClient {

    private LinkKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LinkKitClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var kit : LinkKit.all())
            event.registerBlockEntityRenderer(kit.type(), LinkRenderer::new);
    }
}
