package com.more_recipes.even_more_recipes.quartz.frost.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.quartz.frost.FrostMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Compressed Cryo Chiller's impeller: a partial spinning with the shaft below (recoloured textures). */
public final class FrostClient {

    public static final PartialModel COMPRESSED_IMPELLER = SpinningPartRenderer.partial("compressed_cryo_chiller/impeller");
    public static final PartialModel SUPER_IMPELLER = SpinningPartRenderer.partial("supercompressed_cryo_chiller/impeller");

    private FrostClient() {}

    /** From the client mod constructor: partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FrostClient::registerRenderers);
        modEventBus.addListener(FrostClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, FrostMachines.COMPRESSED_CHILLER.type().get(), COMPRESSED_IMPELLER);
        SpinningPartRenderer.register(event, SupercompressedMachines.CRYO_CHILLER.type().get(), SUPER_IMPELLER);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(FrostMachines.COMPRESSED_CHILLER.type().get(), COMPRESSED_IMPELLER);
        SpinningPartRenderer.visual(SupercompressedMachines.CRYO_CHILLER.type().get(), SUPER_IMPELLER);
    }
}
