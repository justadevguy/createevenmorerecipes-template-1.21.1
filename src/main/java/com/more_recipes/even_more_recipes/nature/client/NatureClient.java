package com.more_recipes.even_more_recipes.nature.client;

import com.more_recipes.even_more_recipes.nature.farm.CropMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Nature update: each stage adds its lines here (partial models, renderers, Flywheel visuals). */
public final class NatureClient {

    // Stage 2: the spinning parts of the Crop Harvester (cutter blades) and Crop Planter (dibbler)
    public static final PartialModel HARVESTER_BLADES = SpinningPartRenderer.partial("crop_harvester/blades");
    public static final PartialModel COMPRESSED_HARVESTER_BLADES = SpinningPartRenderer.partial("compressed_crop_harvester/blades");
    public static final PartialModel PLANTER_DIBBLER = SpinningPartRenderer.partial("crop_planter/dibbler");
    public static final PartialModel COMPRESSED_PLANTER_DIBBLER = SpinningPartRenderer.partial("compressed_crop_planter/dibbler");

    private NatureClient() {}

    /** From the client mod constructor: partial models must exist before models load (the static fields above). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(NatureClient::registerRenderers);
        modEventBus.addListener(NatureClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, CropMachines.HARVESTER.type().get(), HARVESTER_BLADES);
        SpinningPartRenderer.register(event, CropMachines.COMPRESSED_HARVESTER.type().get(), COMPRESSED_HARVESTER_BLADES);
        SpinningPartRenderer.register(event, CropMachines.PLANTER.type().get(), PLANTER_DIBBLER);
        SpinningPartRenderer.register(event, CropMachines.COMPRESSED_PLANTER.type().get(), COMPRESSED_PLANTER_DIBBLER);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SpinningPartRenderer.visual(CropMachines.HARVESTER.type().get(), HARVESTER_BLADES);
            SpinningPartRenderer.visual(CropMachines.COMPRESSED_HARVESTER.type().get(), COMPRESSED_HARVESTER_BLADES);
            SpinningPartRenderer.visual(CropMachines.PLANTER.type().get(), PLANTER_DIBBLER);
            SpinningPartRenderer.visual(CropMachines.COMPRESSED_PLANTER.type().get(), COMPRESSED_PLANTER_DIBBLER);
        });
    }
}
