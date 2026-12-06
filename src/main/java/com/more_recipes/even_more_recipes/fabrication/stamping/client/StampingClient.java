package com.more_recipes.even_more_recipes.fabrication.stamping.client;

import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Stamping Press: the dropping head partial, the renderer and the Flywheel visual. */
public final class StampingClient {

    /** The press head (pole and stamping plate), dropped by {@link StampingPressRenderer} / {@link StampingPressVisual}. */
    public static final PartialModel HEAD = SpinningPartRenderer.partial("stamping_press/head");

    private StampingClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(StampingPresses.STAMPING_PRESS_BE.get(), StampingPressRenderer::new);
    }

    public static void registerVisuals() {
        // The renderer keeps running with Flywheel on: it draws the filter slot (the head is the visual's).
        SimpleBlockEntityVisualizer.builder(StampingPresses.STAMPING_PRESS_BE.get())
            .factory(StampingPressVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }
}
