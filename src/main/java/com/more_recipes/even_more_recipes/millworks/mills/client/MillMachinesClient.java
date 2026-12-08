package com.more_recipes.even_more_recipes.millworks.mills.client;

import com.more_recipes.even_more_recipes.millworks.mills.MillMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of Millworks stage M4 (Mills): the partials (wheels, blades, drum, platen and cam), renderers (Flywheel
 * off) and visuals (Flywheel on). Hooked from {@code MillworksClient.init} with one line.
 */
public final class MillMachinesClient {

    /** The Edge Runner's two stone wheels and their yoke, spinning about the shaft. */
    public static final PartialModel WHEELS = SpinningPartRenderer.partial("edge_runner_mill/wheels");
    /** The Pug Mill's paddles, spinning about the shaft. */
    public static final PartialModel BLADES = SpinningPartRenderer.partial("pug_mill/blades");
    /** The Tumbler's drum, modelled along X and spinning about X. */
    public static final PartialModel DRUM = SpinningPartRenderer.partial("tumbler/drum");
    /** The Printing Press's platen, pressed down along Y. */
    public static final PartialModel PLATEN = SpinningPartRenderer.partial("printing_press/platen");
    /** The Printing Press's drive cam, spinning about the shaft. */
    public static final PartialModel CAM = SpinningPartRenderer.partial("printing_press/cam");

    private MillMachinesClient() {}

    /** From the client mod constructor: the partials above exist, and the listeners are added. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MillMachinesClient::registerRenderers);
        modEventBus.addListener(MillMachinesClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, MillMachines.EDGE_RUNNER.type().get(), WHEELS);
        SpinningPartRenderer.register(event, MillMachines.PUG_MILL.type().get(), BLADES);
        event.registerBlockEntityRenderer(MillMachines.TUMBLER.type().get(), TumblerRenderer::new);
        event.registerBlockEntityRenderer(MillMachines.PRINTING_PRESS_BE.get(), PrintingPressRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(MillMachines.EDGE_RUNNER.type().get(), WHEELS);
        SpinningPartRenderer.visual(MillMachines.PUG_MILL.type().get(), BLADES);
        SimpleBlockEntityVisualizer.builder(MillMachines.TUMBLER.type().get())
            .factory(TumblerVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(MillMachines.PRINTING_PRESS_BE.get())
            .factory(PrintingPressVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }
}
