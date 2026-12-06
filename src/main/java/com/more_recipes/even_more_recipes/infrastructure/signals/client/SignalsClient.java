package com.more_recipes.even_more_recipes.infrastructure.signals.client;

import com.more_recipes.even_more_recipes.infrastructure.signals.BeaconColor;
import com.more_recipes.even_more_recipes.infrastructure.signals.Signals;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Signals stage: the Warning Beacon's spinning lens (one partial per colour) and its renderer. */
public final class SignalsClient {

    private static final PartialModel[] LENSES = {
        SpinningPartRenderer.partial("infrastructure/beacon_lens_amber"),
        SpinningPartRenderer.partial("infrastructure/beacon_lens_red"),
        SpinningPartRenderer.partial("infrastructure/beacon_lens_green"),
        SpinningPartRenderer.partial("infrastructure/beacon_lens_blue"),
    };

    private SignalsClient() {}

    /** From the client mod constructor: loading the class creates the partials before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SignalsClient::registerRenderers);
    }

    static PartialModel lens(BeaconColor color) {
        return LENSES[color.ordinal()];
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Signals.BEACON_BE.get(), context -> new WarningBeaconRenderer());
    }
}
