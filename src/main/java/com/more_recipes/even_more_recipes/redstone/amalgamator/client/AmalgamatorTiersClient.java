package com.more_recipes.even_more_recipes.redstone.amalgamator.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** R11c: the stirrers of the Compressed, Parallel and Routed Amalgamators (every lane draws its own). */
public final class AmalgamatorTiersClient {

    public static final PartialModel COMPRESSED_STIRRER = SpinningPartRenderer.partial("compressed_amalgamator/stirrer");
    public static final PartialModel SUPER_STIRRER = SpinningPartRenderer.partial("supercompressed_amalgamator/stirrer");
    public static final PartialModel PARALLEL_STIRRER = SpinningPartRenderer.partial("parallel_amalgamator/stirrer");
    public static final PartialModel ROUTED_STIRRER = SpinningPartRenderer.partial("routed_amalgamator/stirrer");

    private AmalgamatorTiersClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AmalgamatorTiersClient::registerRenderers);
        modEventBus.addListener(AmalgamatorTiersClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, AmalgamatorTiers.COMPRESSED_AMALGAMATOR.type().get(), COMPRESSED_STIRRER);
        SpinningPartRenderer.register(event, SupercompressedMachines.AMALGAMATOR.type().get(), SUPER_STIRRER);
        SpinningPartRenderer.register(event, AmalgamatorTiers.PARALLEL_AMALGAMATOR.type().get(), PARALLEL_STIRRER);
        SpinningPartRenderer.register(event, AmalgamatorTiers.PARALLEL_LANE.type().get(), PARALLEL_STIRRER);
        SpinningPartRenderer.register(event, AmalgamatorTiers.ROUTED_AMALGAMATOR.type().get(), ROUTED_STIRRER);
        SpinningPartRenderer.register(event, AmalgamatorTiers.ROUTED_LANE.type().get(), ROUTED_STIRRER);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(AmalgamatorTiers.COMPRESSED_AMALGAMATOR.type().get(), COMPRESSED_STIRRER);
        SpinningPartRenderer.visual(SupercompressedMachines.AMALGAMATOR.type().get(), SUPER_STIRRER);
        SpinningPartRenderer.visual(AmalgamatorTiers.PARALLEL_AMALGAMATOR.type().get(), PARALLEL_STIRRER);
        SpinningPartRenderer.visual(AmalgamatorTiers.PARALLEL_LANE.type().get(), PARALLEL_STIRRER);
        SpinningPartRenderer.visual(AmalgamatorTiers.ROUTED_AMALGAMATOR.type().get(), ROUTED_STIRRER);
        SpinningPartRenderer.visual(AmalgamatorTiers.ROUTED_LANE.type().get(), ROUTED_STIRRER);
    }
}
