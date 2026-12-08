package com.more_recipes.even_more_recipes.millworks.railway.client;

import net.neoforged.bus.api.IEventBus;

/**
 * Client side of M6b Railway. Every Railway shape is a static blockstate model (the semaphore arm, the crane spout, the gate
 * arm and lamps all switch by blockstate), so there is no renderer, partial or visual to register.
 */
public final class RailWorksClient {

    private RailWorksClient() {}

    public static void init(IEventBus modEventBus) {}
}
