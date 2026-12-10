package com.more_recipes.even_more_recipes.drivetrain.stage1.client;

import com.more_recipes.even_more_recipes.drivetrain.stage1.DrivetrainStage1;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-side registration for Drivetrain Stage 1: partials, renderers, and Flywheel visuals.
 */
public final class DrivetrainStage1Client {

    public static final PartialModel WOODEN_SHAFT = SpinningPartRenderer.partial("wooden_shaft/shaft");
    public static final PartialModel WOODEN_COGWHEEL = SpinningPartRenderer.partial("wooden_cogwheel/cog");

    private DrivetrainStage1Client() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(DrivetrainStage1Client::registerRenderers);
        modEventBus.addListener(DrivetrainStage1Client::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, DrivetrainStage1.WOODEN_SHAFT_BE.get(), WOODEN_SHAFT);
        SpinningPartRenderer.register(event, DrivetrainStage1.WOODEN_COGWHEEL_BE.get(), WOODEN_COGWHEEL);
        event.registerBlockEntityRenderer(DrivetrainStage1.HALF_SHAFT_BE.get(), HalfShaftRenderer::new);
        SpinningPartRenderer.register(event, DrivetrainStage1.STUB_COGWHEEL_BE.get(), AllPartialModels.SHAFTLESS_COGWHEEL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(DrivetrainStage1.WOODEN_SHAFT_BE.get(), WOODEN_SHAFT);
        SpinningPartRenderer.visual(DrivetrainStage1.WOODEN_COGWHEEL_BE.get(), WOODEN_COGWHEEL);
        SimpleBlockEntityVisualizer.builder(DrivetrainStage1.HALF_SHAFT_BE.get())
            .factory(HalfShaftRenderer.visual())
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(DrivetrainStage1.STUB_COGWHEEL_BE.get())
            .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFTLESS_COGWHEEL))
            .skipVanillaRender(be -> true)
            .apply();
    }
}
