package com.more_recipes.even_more_recipes.hardware.coil.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.hardware.coil.CoilWinders;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Coil Winder machines: the wire spool (a partial) spinning with the shaft below. */
public final class CoilWinderClient {

    public static final PartialModel SPOOL = SpinningPartRenderer.partial("coil_winder/spool");
    public static final PartialModel COMPRESSED_SPOOL = SpinningPartRenderer.partial("compressed_coil_winder/spool");
    public static final PartialModel SUPER_SPOOL = SpinningPartRenderer.partial("supercompressed_coil_winder/spool");
    public static final PartialModel PARALLEL_SPOOL = SpinningPartRenderer.partial("parallel_coil_winder/spool");
    public static final PartialModel ROUTED_SPOOL = SpinningPartRenderer.partial("routed_coil_winder/spool");

    private CoilWinderClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CoilWinderClient::registerRenderers);
        modEventBus.addListener(CoilWinderClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, CoilWinders.COIL_WINDER.type().get(), SPOOL);
        SpinningPartRenderer.register(event, CoilWinders.COMPRESSED_COIL_WINDER.type().get(), COMPRESSED_SPOOL);
        SpinningPartRenderer.register(event, SupercompressedMachines.COIL_WINDER.type().get(), SUPER_SPOOL);
        SpinningPartRenderer.register(event, CoilWinders.PARALLEL_COIL_WINDER.type().get(), PARALLEL_SPOOL);
        SpinningPartRenderer.register(event, CoilWinders.PARALLEL_LANE.type().get(), PARALLEL_SPOOL);
        SpinningPartRenderer.register(event, CoilWinders.ROUTED_COIL_WINDER.type().get(), ROUTED_SPOOL);
        SpinningPartRenderer.register(event, CoilWinders.ROUTED_LANE.type().get(), ROUTED_SPOOL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(CoilWinders.COIL_WINDER.type().get(), SPOOL);
        SpinningPartRenderer.visual(CoilWinders.COMPRESSED_COIL_WINDER.type().get(), COMPRESSED_SPOOL);
        SpinningPartRenderer.visual(SupercompressedMachines.COIL_WINDER.type().get(), SUPER_SPOOL);
        SpinningPartRenderer.visual(CoilWinders.PARALLEL_COIL_WINDER.type().get(), PARALLEL_SPOOL);
        SpinningPartRenderer.visual(CoilWinders.PARALLEL_LANE.type().get(), PARALLEL_SPOOL);
        SpinningPartRenderer.visual(CoilWinders.ROUTED_COIL_WINDER.type().get(), ROUTED_SPOOL);
        SpinningPartRenderer.visual(CoilWinders.ROUTED_LANE.type().get(), ROUTED_SPOOL);
    }
}
