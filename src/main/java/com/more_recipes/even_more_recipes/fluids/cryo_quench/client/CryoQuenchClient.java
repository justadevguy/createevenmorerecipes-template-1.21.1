package com.more_recipes.even_more_recipes.fluids.cryo_quench.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenches;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for the Cryo-Quench Chamber and its Compressed tier (spinning impeller). */
public final class CryoQuenchClient {

    public static final PartialModel IMPELLER = SpinningPartRenderer.partial("cryo_quench_chamber/impeller");
    public static final PartialModel COMPRESSED_IMPELLER = SpinningPartRenderer.partial("compressed_cryo_quench_chamber/impeller");
    public static final PartialModel SUPER_IMPELLER = SpinningPartRenderer.partial("supercompressed_cryo_quench_chamber/impeller");

    private CryoQuenchClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CryoQuenchClient::registerRenderers);
        modEventBus.addListener(CryoQuenchClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, CryoQuenches.CHAMBER.type().get(), IMPELLER);
        SpinningPartRenderer.register(event, CryoQuenches.COMPRESSED_CHAMBER.type().get(), COMPRESSED_IMPELLER);
        SpinningPartRenderer.register(event, SupercompressedMachines.CRYO_QUENCH_CHAMBER.type().get(), SUPER_IMPELLER);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(CryoQuenches.CHAMBER.type().get(), IMPELLER);
        SpinningPartRenderer.visual(CryoQuenches.COMPRESSED_CHAMBER.type().get(), COMPRESSED_IMPELLER);
        SpinningPartRenderer.visual(SupercompressedMachines.CRYO_QUENCH_CHAMBER.type().get(), SUPER_IMPELLER);
    }
}
