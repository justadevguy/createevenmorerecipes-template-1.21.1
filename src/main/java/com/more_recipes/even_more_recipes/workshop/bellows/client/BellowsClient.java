package com.more_recipes.even_more_recipes.workshop.bellows.client;

import com.more_recipes.even_more_recipes.workshop.bellows.Bellows;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Bellows's pumping parts (body and head) and shaft: a renderer when Flywheel is off, a visual when it is on. */
public final class BellowsClient {

    public static final PartialModel BODY = SpinningPartRenderer.partial("bellows/body");
    public static final PartialModel HEAD = SpinningPartRenderer.partial("bellows/head");

    private BellowsClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Bellows.BELLOWS.type().get(), BellowsRenderer::new);
    }

    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(Bellows.BELLOWS.type().get())
            .factory(BellowsRenderer.Visual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }
}
