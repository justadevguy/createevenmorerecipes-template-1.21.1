package com.more_recipes.even_more_recipes.quartz.rose.client;

import com.more_recipes.even_more_recipes.quartz.rose.RoseQuartzBlocks;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client side of Quartz stage Q4: the Sequencer's screen. Called from {@code QuartzClient.init}. */
public final class RoseQuartzClient {
    private RoseQuartzClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(RoseQuartzClient::registerScreens);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(RoseQuartzBlocks.SEQUENCER_MENU.get(), QuartzSequencerScreen::new);
    }
}
