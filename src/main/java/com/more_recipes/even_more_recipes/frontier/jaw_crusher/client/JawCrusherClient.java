package com.more_recipes.even_more_recipes.frontier.jaw_crusher.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Jaw Crusher's rotor (eccentric cam and flywheel): a partial spinning with the shaft below. */
public final class JawCrusherClient {

    public static final PartialModel ROTOR = SpinningPartRenderer.partial("jaw_crusher/rotor");
    public static final PartialModel CALLOY_ROTOR = SpinningPartRenderer.partial("calloy_jaw_crusher/rotor");
    public static final PartialModel COMPRESSED_ROTOR = SpinningPartRenderer.partial("compressed_jaw_crusher/rotor");
    public static final PartialModel SUPER_ROTOR = SpinningPartRenderer.partial("supercompressed_jaw_crusher/rotor");

    private JawCrusherClient() {}

    /** Must run during client mod construction, before models load; binds its own renderer and visual listeners. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(JawCrusherClient::registerRenderers);
        modEventBus.addListener(JawCrusherClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, JawCrushers.CRUSHER.type().get(), ROTOR);
        SpinningPartRenderer.register(event, JawCrushers.CALLOY_CRUSHER.type().get(), CALLOY_ROTOR);
        SpinningPartRenderer.register(event, JawCrushers.COMPRESSED_CRUSHER.type().get(), COMPRESSED_ROTOR);
        SpinningPartRenderer.register(event, SupercompressedMachines.JAW_CRUSHER.type().get(), SUPER_ROTOR);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(JawCrushers.CRUSHER.type().get(), ROTOR);
        SpinningPartRenderer.visual(JawCrushers.CALLOY_CRUSHER.type().get(), CALLOY_ROTOR);
        SpinningPartRenderer.visual(JawCrushers.COMPRESSED_CRUSHER.type().get(), COMPRESSED_ROTOR);
        SpinningPartRenderer.visual(SupercompressedMachines.JAW_CRUSHER.type().get(), SUPER_ROTOR);
    }
}
