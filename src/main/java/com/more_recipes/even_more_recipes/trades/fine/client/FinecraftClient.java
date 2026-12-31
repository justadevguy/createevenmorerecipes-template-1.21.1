package com.more_recipes.even_more_recipes.trades.fine.client;

import com.more_recipes.even_more_recipes.trades.fine.Finecraft;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the five precision benches (grinding disc, punch drum, key cam, tuning peg, binding press) and the organ's shaft. */
public final class FinecraftClient {

    public static final PartialModel DISC = SpinningPartRenderer.partial("lens_grinder/disc");
    public static final PartialModel DRUM = SpinningPartRenderer.partial("roll_punch/drum");
    public static final PartialModel CAM = SpinningPartRenderer.partial("locksmiths_bench/cam");
    public static final PartialModel PEG = SpinningPartRenderer.partial("luthiers_bench/peg");
    public static final PartialModel PRESS = SpinningPartRenderer.partial("bookbinders_bench/press");

    private FinecraftClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FinecraftClient::registerRenderers);
        modEventBus.addListener(FinecraftClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Finecraft.LENS_GRINDER.type().get(), DISC);
        SpinningPartRenderer.register(event, Finecraft.ROLL_PUNCH.type().get(), DRUM);
        SpinningPartRenderer.register(event, Finecraft.LOCKSMITHS_BENCH.type().get(), CAM);
        SpinningPartRenderer.register(event, Finecraft.LUTHIERS_BENCH.type().get(), PEG);
        SpinningPartRenderer.register(event, Finecraft.BOOKBINDERS_BENCH.type().get(), PRESS);
        event.registerBlockEntityRenderer(Finecraft.BARREL_ORGAN_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Finecraft.LENS_GRINDER.type().get(), DISC);
        SpinningPartRenderer.visual(Finecraft.ROLL_PUNCH.type().get(), DRUM);
        SpinningPartRenderer.visual(Finecraft.LOCKSMITHS_BENCH.type().get(), CAM);
        SpinningPartRenderer.visual(Finecraft.LUTHIERS_BENCH.type().get(), PEG);
        SpinningPartRenderer.visual(Finecraft.BOOKBINDERS_BENCH.type().get(), PRESS);
        event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(Finecraft.BARREL_ORGAN_BE.get())
            .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT)).apply());
    }
}
