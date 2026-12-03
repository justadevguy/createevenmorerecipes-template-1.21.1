package com.more_recipes.even_more_recipes.parallel.client;

import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.util.BottomShaftRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for the parallel machines, called from {@code CreateEvenMoreRecipesClient}. */
public final class ParallelClient {

    private ParallelClient() {}

    /** Client mod construction: partials must exist before models load. */
    public static void init() {
        ParallelPartials.init();
    }

    /** Renderers, used when Flywheel is off. */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ParallelMachines.PRESS_BE.get(), ParallelPressRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.MIXER_BE.get(), ParallelMixerRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.DEPLOYER_BE.get(), ParallelDeployerRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.DUAL_ARM_BE.get(), DualArmRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.ASSEMBLY_STATION_BE.get(), AssemblyStationRenderer::new);
    }

    /** Flywheel visuals (FMLClientSetupEvent). */
    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(ParallelMachines.PRESS_BE.get())
            .factory(ParallelPressVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(ParallelMachines.MIXER_BE.get())
            .factory(ParallelMixerVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
        // The renderer still runs alongside (held items, filter slot), as for Create's deployer.
        SimpleBlockEntityVisualizer.builder(ParallelMachines.DEPLOYER_BE.get())
            .factory(ParallelDeployerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        // The renderer still runs alongside (held items), as for Create's arm.
        SimpleBlockEntityVisualizer.builder(ParallelMachines.DUAL_ARM_BE.get())
            .factory(DualArmVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        // Shaft below; the renderer still draws the items on top.
        SimpleBlockEntityVisualizer.builder(ParallelMachines.ASSEMBLY_STATION_BE.get())
            .factory(BottomShaftRenderer.visual())
            .skipVanillaRender(be -> false)
            .apply();
    }
}
