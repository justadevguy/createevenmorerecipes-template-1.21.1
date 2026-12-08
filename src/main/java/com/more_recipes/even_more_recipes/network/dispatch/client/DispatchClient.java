package com.more_recipes.even_more_recipes.network.dispatch.client;

import com.more_recipes.even_more_recipes.network.dispatch.Dispatch;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client side of the Dispatch Core: its screen. */
public final class DispatchClient {

    private DispatchClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(DispatchClient::registerScreens);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Dispatch.MENU.get(), DispatchCoreScreen::new);
    }
}
