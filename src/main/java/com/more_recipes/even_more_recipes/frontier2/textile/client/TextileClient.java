package com.more_recipes.even_more_recipes.frontier2.textile.client;

import com.more_recipes.even_more_recipes.frontier2.textile.Textile;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Rope Walk's hook and the Cobbler's Bench's stitching wheel: partials spinning with the shaft below. */
public final class TextileClient {

    public static final PartialModel HOOK = SpinningPartRenderer.partial("rope_walk/hook");
    public static final PartialModel STITCHER = SpinningPartRenderer.partial("cobbler_bench/stitcher");

    private TextileClient() {}

    /** From {@code Frontier2Client.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TextileClient::registerRenderers);
        modEventBus.addListener(TextileClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Textile.ROPE_WALK.type().get(), HOOK);
        SpinningPartRenderer.register(event, Textile.COBBLER_BENCH.type().get(), STITCHER);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Textile.ROPE_WALK.type().get(), HOOK);
        SpinningPartRenderer.visual(Textile.COBBLER_BENCH.type().get(), STITCHER);
    }
}
