package com.more_recipes.even_more_recipes.quartz.prismatic.client;

import com.more_recipes.even_more_recipes.quartz.prismatic.PrismLampBlock;
import com.more_recipes.even_more_recipes.quartz.prismatic.Prismatic;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * Client side of the Prismatic stage: the lit Prism Lamp model has tint index 0, which this block colour handler
 * answers with the colour of the blockstate. One model and one texture instead of seven.
 */
public final class PrismaticClient {
    private PrismaticClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(PrismaticClient::registerBlockColors);
    }

    private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> Prismatic.TINTS[state.getValue(PrismLampBlock.COLOR)],
            Prismatic.PRISM_LAMP.get());
    }
}
