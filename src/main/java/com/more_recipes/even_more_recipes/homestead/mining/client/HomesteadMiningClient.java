package com.more_recipes.even_more_recipes.homestead.mining.client;

import com.more_recipes.even_more_recipes.homestead.mining.HomesteadMining;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HomesteadMiningClient {

    private HomesteadMiningClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HomesteadMiningClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HomesteadMining.HANDCAR_ENTITY.get(),
            ctx -> new MinecartRenderer<>(ctx, ModelLayers.MINECART));
    }
}
