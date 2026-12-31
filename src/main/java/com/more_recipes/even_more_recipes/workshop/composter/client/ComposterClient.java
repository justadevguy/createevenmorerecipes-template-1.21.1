package com.more_recipes.even_more_recipes.workshop.composter.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Composter Drums' tumbling stirrer: a partial spinning with the shaft below. */
public final class ComposterClient {

    public static final PartialModel STIRRER = SpinningPartRenderer.partial("composter_drum/stirrer");
    public static final PartialModel COMPRESSED_STIRRER = SpinningPartRenderer.partial("compressed_composter_drum/stirrer");
    public static final PartialModel SUPER_STIRRER = SpinningPartRenderer.partial("supercompressed_composter_drum/stirrer");

    private ComposterClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, ComposterDrums.DRUM.type().get(), STIRRER);
        SpinningPartRenderer.register(event, ComposterDrums.COMPRESSED_DRUM.type().get(), COMPRESSED_STIRRER);
        SpinningPartRenderer.register(event, SupercompressedMachines.COMPOSTER_DRUM.type().get(), SUPER_STIRRER);
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(ComposterDrums.DRUM.type().get(), STIRRER);
        SpinningPartRenderer.visual(ComposterDrums.COMPRESSED_DRUM.type().get(), COMPRESSED_STIRRER);
        SpinningPartRenderer.visual(SupercompressedMachines.COMPOSTER_DRUM.type().get(), SUPER_STIRRER);
    }
}
