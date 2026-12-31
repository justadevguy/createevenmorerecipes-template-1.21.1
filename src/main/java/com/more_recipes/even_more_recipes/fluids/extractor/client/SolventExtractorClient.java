package com.more_recipes.even_more_recipes.fluids.extractor.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorTiers;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractors;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for the Solvent Extractor and its Compressed tier (spinning agitator). */
public final class SolventExtractorClient {

    public static final PartialModel AGITATOR = SpinningPartRenderer.partial("solvent_extractor/agitator");
    public static final PartialModel COMPRESSED_AGITATOR = SpinningPartRenderer.partial("compressed_solvent_extractor/agitator");
    public static final PartialModel SUPER_AGITATOR = SpinningPartRenderer.partial("supercompressed_solvent_extractor/agitator");

    private SolventExtractorClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SolventExtractorClient::registerRenderers);
        modEventBus.addListener(SolventExtractorClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, SolventExtractors.EXTRACTOR.type().get(), AGITATOR);
        SpinningPartRenderer.register(event, SolventExtractors.COMPRESSED_EXTRACTOR.type().get(), COMPRESSED_AGITATOR);
        SpinningPartRenderer.register(event, SupercompressedMachines.SOLVENT_EXTRACTOR.type().get(), SUPER_AGITATOR);
        for (var type : SolventExtractorTiers.types())
            SpinningPartRenderer.register(event, type, AGITATOR);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(SolventExtractors.EXTRACTOR.type().get(), AGITATOR);
        SpinningPartRenderer.visual(SolventExtractors.COMPRESSED_EXTRACTOR.type().get(), COMPRESSED_AGITATOR);
        SpinningPartRenderer.visual(SupercompressedMachines.SOLVENT_EXTRACTOR.type().get(), SUPER_AGITATOR);
        for (var type : SolventExtractorTiers.types())
            SpinningPartRenderer.visual(type, AGITATOR);
    }
}
