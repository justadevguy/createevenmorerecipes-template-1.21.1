package com.more_recipes.even_more_recipes.workshop.fisher.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.fisher.Fishers;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Mechanical Fisher's moving parts: the spool (with the shaft stub) turning with the shaft, and the line with a net
 * at its end bobbing in the pool. A renderer when Flywheel is off, a visual when it is on.
 */
public final class FisherClient {

    public static final PartialModel SPOOL = SpinningPartRenderer.partial("mechanical_fisher/spool");
    public static final PartialModel LINE = SpinningPartRenderer.partial("mechanical_fisher/line");
    public static final PartialModel NET = SpinningPartRenderer.partial("mechanical_fisher/net");
    public static final PartialModel COMPRESSED_SPOOL = SpinningPartRenderer.partial("compressed_mechanical_fisher/spool");
    public static final PartialModel COMPRESSED_LINE = SpinningPartRenderer.partial("compressed_mechanical_fisher/line");
    public static final PartialModel COMPRESSED_NET = SpinningPartRenderer.partial("compressed_mechanical_fisher/net");

    private FisherClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Fishers.FISHER.type().get(), FisherRenderer::new);
        event.registerBlockEntityRenderer(Fishers.COMPRESSED_FISHER.type().get(), FisherRenderer::new);
        event.registerBlockEntityRenderer(SupercompressedMachines.FISHER.type().get(), FisherRenderer::new);
    }

    public static void registerVisuals() {
        for (var machine : java.util.List.of(Fishers.FISHER, Fishers.COMPRESSED_FISHER, SupercompressedMachines.FISHER))
            SimpleBlockEntityVisualizer.builder(machine.type().get())
                .factory(FisherRenderer.Visual::new)
                .skipVanillaRender(be -> true)
                .apply();
    }
}
