package com.more_recipes.even_more_recipes.fabrication.hobber.client;

import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Gear Hobber's cutter: a partial (the shaft and the spiral hob) spinning with the shaft below. */
public final class HobberClient {

    public static final PartialModel HOB = SpinningPartRenderer.partial("gear_hobber/hob");

    private HobberClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, GearHobbers.HOBBER.type().get(), HOB);
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(GearHobbers.HOBBER.type().get(), HOB);
    }
}
