package com.more_recipes.even_more_recipes.parallel.client;

import java.util.List;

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
        // Routed and Compressed Parallel machines: the same renderers (they pick their tier's parts by block).
        event.registerBlockEntityRenderer(ParallelMachines.ROUTED_PRESS_BE.get(), ParallelPressRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.COMPRESSED_PRESS_BE.get(), ParallelPressRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.ROUTED_MIXER_BE.get(), ParallelMixerRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.COMPRESSED_MIXER_BE.get(), ParallelMixerRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.ROUTED_DEPLOYER_BE.get(), ParallelDeployerRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.COMPRESSED_DEPLOYER_BE.get(), ParallelDeployerRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.ROUTED_DUAL_ARM_BE.get(), DualArmRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.COMPRESSED_DUAL_ARM_BE.get(), DualArmRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.ROUTED_ASSEMBLY_STATION_BE.get(), AssemblyStationRenderer::new);
        event.registerBlockEntityRenderer(ParallelMachines.COMPRESSED_ASSEMBLY_STATION_BE.get(), AssemblyStationRenderer::new);
    }

    /** Flywheel visuals (FMLClientSetupEvent). */
    public static void registerVisuals() {
        // Every tier of a machine shares a visual (it picks the tier's parts by block).
        for (var type : List.of(ParallelMachines.PRESS_BE.get(), ParallelMachines.ROUTED_PRESS_BE.get(),
            ParallelMachines.COMPRESSED_PRESS_BE.get()))
            SimpleBlockEntityVisualizer.builder(type)
                .factory(ParallelPressVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
        for (var type : List.of(ParallelMachines.MIXER_BE.get(), ParallelMachines.ROUTED_MIXER_BE.get(),
            ParallelMachines.COMPRESSED_MIXER_BE.get()))
            SimpleBlockEntityVisualizer.builder(type)
                .factory(ParallelMixerVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
        // The renderer still runs alongside (held items, filter slot), as for Create's deployer.
        for (var type : List.of(ParallelMachines.DEPLOYER_BE.get(), ParallelMachines.ROUTED_DEPLOYER_BE.get(),
            ParallelMachines.COMPRESSED_DEPLOYER_BE.get()))
            SimpleBlockEntityVisualizer.builder(type)
                .factory(ParallelDeployerVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
        // The renderer still runs alongside (held items), as for Create's arm.
        for (var type : List.of(ParallelMachines.DUAL_ARM_BE.get(), ParallelMachines.ROUTED_DUAL_ARM_BE.get(),
            ParallelMachines.COMPRESSED_DUAL_ARM_BE.get()))
            SimpleBlockEntityVisualizer.builder(type)
                .factory(DualArmVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
        // Shaft below; the renderer still draws the items on top.
        for (var type : List.of(ParallelMachines.ASSEMBLY_STATION_BE.get(), ParallelMachines.ROUTED_ASSEMBLY_STATION_BE.get(),
            ParallelMachines.COMPRESSED_ASSEMBLY_STATION_BE.get()))
            SimpleBlockEntityVisualizer.builder(type)
                .factory(BottomShaftRenderer.visual())
                .skipVanillaRender(be -> false)
                .apply();
    }
}
