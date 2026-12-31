package com.more_recipes.even_more_recipes.frontier.sprinkler.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.frontier.sprinkler.Sprinklers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Irrigation Sprinkler's head (neck, arms and nozzles): a partial spinning with the shaft below. */
public final class SprinklerClient {

    public static final PartialModel HEAD = SpinningPartRenderer.partial("irrigation_sprinkler/head");
    public static final PartialModel CALLOY_HEAD = SpinningPartRenderer.partial("calloy_irrigation_sprinkler/head");
    public static final PartialModel COMPRESSED_HEAD = SpinningPartRenderer.partial("compressed_irrigation_sprinkler/head");
    public static final PartialModel SUPER_HEAD = SpinningPartRenderer.partial("supercompressed_irrigation_sprinkler/head");

    private SprinklerClient() {}

    /** Must run during client mod construction, before models load; binds its own renderer and visual listeners. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SprinklerClient::registerRenderers);
        modEventBus.addListener(SprinklerClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Sprinklers.SPRINKLER.type().get(), HEAD);
        SpinningPartRenderer.register(event, Sprinklers.CALLOY_SPRINKLER.type().get(), CALLOY_HEAD);
        SpinningPartRenderer.register(event, Sprinklers.COMPRESSED_SPRINKLER.type().get(), COMPRESSED_HEAD);
        SpinningPartRenderer.register(event, SupercompressedMachines.IRRIGATION_SPRINKLER.type().get(), SUPER_HEAD);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Sprinklers.SPRINKLER.type().get(), HEAD);
        SpinningPartRenderer.visual(Sprinklers.CALLOY_SPRINKLER.type().get(), CALLOY_HEAD);
        SpinningPartRenderer.visual(Sprinklers.COMPRESSED_SPRINKLER.type().get(), COMPRESSED_HEAD);
        SpinningPartRenderer.visual(SupercompressedMachines.IRRIGATION_SPRINKLER.type().get(), SUPER_HEAD);
    }
}
