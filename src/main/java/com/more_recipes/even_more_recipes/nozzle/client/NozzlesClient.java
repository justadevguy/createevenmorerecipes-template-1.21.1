package com.more_recipes.even_more_recipes.nozzle.client;

import com.more_recipes.even_more_recipes.nozzle.Nozzles;

import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** Client side of the nozzles. */
public final class NozzlesClient {
    private NozzlesClient() {}

    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Nozzles.AIR_FLOW.get(), NozzleAirFlowParticle.Factory::new);
    }
}
