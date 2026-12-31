package com.more_recipes.even_more_recipes.frontier2.gear.client;

import com.more_recipes.even_more_recipes.frontier2.gear.Gear;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Fletcher's Bench's fletching wheel: a partial spinning with the shaft below. */
public final class GearClient {

    public static final PartialModel WHEEL = SpinningPartRenderer.partial("fletchers_bench/wheel");

    private GearClient() {}

    /** From {@code Frontier2Client.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GearClient::registerRenderers);
        modEventBus.addListener(GearClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Gear.FLETCHERS_BENCH.type().get(), WHEEL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Gear.FLETCHERS_BENCH.type().get(), WHEEL);
    }
}
