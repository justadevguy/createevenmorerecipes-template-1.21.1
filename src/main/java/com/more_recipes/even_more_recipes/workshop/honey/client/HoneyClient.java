package com.more_recipes.even_more_recipes.workshop.honey.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractors;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Honey Extractor's honeycomb drum: a partial spinning with the shaft below. */
public final class HoneyClient {

    public static final PartialModel DRUM = SpinningPartRenderer.partial("honey_extractor/drum");

    private HoneyClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, HoneyExtractors.EXTRACTOR.type().get(), DRUM);
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(HoneyExtractors.EXTRACTOR.type().get(), DRUM);
    }
}
