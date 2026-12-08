package com.more_recipes.even_more_recipes.millworks.kitchen.client;

import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client side of Millworks M3 Kitchen: the Cooking Range's screen and the renderer of the food on its hob. */
public final class KitchenWorksClient {

    private KitchenWorksClient() {}

    /** From {@code MillworksClient.init}, during client mod construction. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(KitchenWorksClient::registerScreens);
        modEventBus.addListener(KitchenWorksClient::registerRenderers);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(KitchenWorks.COOKING_RANGE_MENU.get(), CookingRangeScreen::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(KitchenWorks.COOKING_RANGE_BE.get(), CookingRangeRenderer::new);
    }
}
