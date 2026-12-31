package com.more_recipes.even_more_recipes.measuring.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.measuring.Measuring;
import com.more_recipes.even_more_recipes.measuring.flow.FlowGates;
import com.more_recipes.even_more_recipes.measuring.panel.Panels;
import com.more_recipes.even_more_recipes.measuring.ponder.MeasuringPonder;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.more_recipes.even_more_recipes.measuring.kit.InstrumentKit;

/** Client side of the kinetic instruments: needle partials, the shared renderer, shaft visuals and Ponder. */
public final class MeasuringClient {

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/measuring/" + path));
    }

    public static final PartialModel NEEDLE = partial("needle");
    public static final PartialModel MARKER = partial("marker");
    public static final PartialModel LAMP = partial("lamp");

    private MeasuringClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MeasuringClient::registerRenderers);
        modEventBus.addListener(MeasuringClient::clientSetup);
        MeasuringPonder.register();
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var instrument : Measuring.all())
            event.registerBlockEntityRenderer(instrument.type().get(), InstrumentRenderer::new);
        for (var panel : Panels.all())
            event.registerBlockEntityRenderer(panel.type().get(), PanelRenderer::new);
        for (var type : InstrumentKit.gaugeTypes())
            event.registerBlockEntityRenderer(type, InstrumentRenderer::new);
        for (var type : InstrumentKit.panelTypes())
            event.registerBlockEntityRenderer(type, PanelRenderer::new);
        for (var gate : FlowGates.all())
            event.registerBlockEntityRenderer(gate.type().get(), FlowGateRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        for (var type : InstrumentKit.gaugeTypes())
            SimpleBlockEntityVisualizer.builder(type)
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> false)
                .apply();
        for (var instrument : Measuring.all())
            SimpleBlockEntityVisualizer.builder(instrument.type().get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> false)
                .apply();
    }
}
