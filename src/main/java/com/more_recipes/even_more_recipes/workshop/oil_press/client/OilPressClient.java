package com.more_recipes.even_more_recipes.workshop.oil_press.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Seed Oil Press's screw and capstan bars: a partial spinning with the shaft below. */
public final class OilPressClient {

    public static final PartialModel SCREW = SpinningPartRenderer.partial("seed_oil_press/screw");
    public static final PartialModel COMPRESSED_SCREW = SpinningPartRenderer.partial("compressed_seed_oil_press/screw");
    public static final PartialModel SUPER_SCREW = SpinningPartRenderer.partial("supercompressed_seed_oil_press/screw");

    private OilPressClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, OilPresses.PRESS.type().get(), SCREW);
        SpinningPartRenderer.register(event, OilPresses.COMPRESSED_PRESS.type().get(), COMPRESSED_SCREW);
        SpinningPartRenderer.register(event, SupercompressedMachines.SEED_OIL_PRESS.type().get(), SUPER_SCREW);
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(OilPresses.PRESS.type().get(), SCREW);
        SpinningPartRenderer.visual(OilPresses.COMPRESSED_PRESS.type().get(), COMPRESSED_SCREW);
        SpinningPartRenderer.visual(SupercompressedMachines.SEED_OIL_PRESS.type().get(), SUPER_SCREW);
    }
}
