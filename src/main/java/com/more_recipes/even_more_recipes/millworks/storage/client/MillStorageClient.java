package com.more_recipes.even_more_recipes.millworks.storage.client;

import com.more_recipes.even_more_recipes.millworks.storage.MillStorage;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client side of the Storage stage: the Pallet Rack's shelf items and the Postbox screen. */
public final class MillStorageClient {

    private MillStorageClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MillStorageClient::registerRenderers);
        modEventBus.addListener(MillStorageClient::registerScreens);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MillStorage.PALLET_RACK_BE.get(), PalletRackRenderer::new);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(MillStorage.POSTBOX_MENU.get(), PostboxScreen::new);
    }
}
