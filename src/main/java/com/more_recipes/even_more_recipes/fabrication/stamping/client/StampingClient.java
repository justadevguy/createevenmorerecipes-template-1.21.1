package com.more_recipes.even_more_recipes.fabrication.stamping.client;

import com.more_recipes.even_more_recipes.fabrication.stamping.ParallelStampingPressBlock;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPressBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingTiers;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the Stamping Press and its Parallel / Routed tiers: the dropping head partials (the tiers' have a red
 * / magenta pole), the renderer and the Flywheel visual, which draw one head per lane.
 */
public final class StampingClient {

    /** The press head (pole and stamping plate), dropped by {@link StampingPressRenderer} / {@link StampingPressVisual}. */
    public static final PartialModel HEAD = SpinningPartRenderer.partial("stamping_press/head");
    public static final PartialModel PARALLEL_HEAD = SpinningPartRenderer.partial("parallel_stamping_press/head");
    public static final PartialModel ROUTED_HEAD = SpinningPartRenderer.partial("routed_stamping_press/head");

    private StampingClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    /** The head partial for a placed Stamping Press of any tier. */
    public static PartialModel headFor(BlockState state) {
        if (state.getBlock() instanceof ParallelStampingPressBlock parallel)
            return parallel.tier == ParallelTier.ROUTED ? ROUTED_HEAD : PARALLEL_HEAD;
        return HEAD;
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(StampingPresses.STAMPING_PRESS_BE.get(), StampingPressRenderer::new);
        for (ParallelTier tier : StampingTiers.TIERS)
            event.registerBlockEntityRenderer(StampingTiers.type(tier), StampingPressRenderer::new);
    }

    public static void registerVisuals() {
        visual(StampingPresses.STAMPING_PRESS_BE.get());
        for (ParallelTier tier : StampingTiers.TIERS)
            visual(StampingTiers.type(tier));
    }

    // The renderer keeps running with Flywheel on: it draws the filter slot (the heads are the visual's).
    private static <BE extends StampingPressBlockEntity> void visual(BlockEntityType<BE> type) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(StampingPressVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }
}
