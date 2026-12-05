package com.more_recipes.even_more_recipes.workshop.loom.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.loom.Looms;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Mechanical Loom's shuttle carrier: a partial that sweeps round the warp threads with the shaft below. */
public final class LoomClient {

    public static final PartialModel SHUTTLE = SpinningPartRenderer.partial("mechanical_loom/shuttle");

    private LoomClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Looms.LOOM.type().get(), SHUTTLE);
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(Looms.LOOM.type().get(), SHUTTLE);
    }
}
