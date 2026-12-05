package com.more_recipes.even_more_recipes.workshop.trip_hammer.client;

import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerTiers;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.ParallelTripHammerBlock;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the Compressed and Parallel Trip Hammers: their tinted head partials (dark steel, red, magenta,
 * crimson) and the shared {@link TripHammerRenderer} / {@link TripHammerVisual}, which draw one head per lane.
 */
public final class HammerTiersClient {

    public static final PartialModel COMPRESSED_HEAD = SpinningPartRenderer.partial("compressed_trip_hammer/head");
    public static final PartialModel PARALLEL_HEAD = SpinningPartRenderer.partial("parallel_trip_hammer/head");
    public static final PartialModel ROUTED_HEAD = SpinningPartRenderer.partial("routed_trip_hammer/head");
    public static final PartialModel COMPRESSED_PARALLEL_HEAD = SpinningPartRenderer.partial("compressed_parallel_trip_hammer/head");

    private HammerTiersClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    /** The hammer head partial for a placed Trip Hammer of any tier. */
    public static PartialModel headFor(BlockState state) {
        if (state.getBlock() instanceof ParallelTripHammerBlock parallel)
            return parallel.tier.pick(PARALLEL_HEAD, ROUTED_HEAD, COMPRESSED_PARALLEL_HEAD);
        if (state.is(HammerTiers.COMPRESSED_TRIP_HAMMER.get()))
            return COMPRESSED_HEAD;
        return TripHammerClient.HEAD;
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HammerTiers.COMPRESSED_TRIP_HAMMER_BE.get(), TripHammerRenderer::new);
        for (ParallelTier tier : ParallelTier.values())
            event.registerBlockEntityRenderer(HammerTiers.parallelType(tier), TripHammerRenderer::new);
    }

    public static void registerVisuals() {
        visual(HammerTiers.COMPRESSED_TRIP_HAMMER_BE.get());
        for (ParallelTier tier : ParallelTier.values())
            visual(HammerTiers.parallelType(tier));
    }

    // The renderer keeps running with Flywheel on: it draws the filter slot (the heads are the visual's).
    private static <BE extends com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlockEntity> void visual(
        BlockEntityType<BE> type) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(TripHammerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }
}
