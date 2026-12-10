package com.more_recipes.even_more_recipes.hardware.kinetic.client;

import com.more_recipes.even_more_recipes.hardware.kinetic.HardwareKinetic;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client rendering and Flywheel visuals for hardware kinetic blocks. */
public final class HardwareKineticClient {

    private HardwareKineticClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HardwareKineticClient::registerRenderers);
        modEventBus.addListener(HardwareKineticClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HardwareKinetic.REINFORCED_CHAIN_DRIVE_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HardwareKinetic.SPRING_TENSIONER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HardwareKinetic.PILLOW_BEARING_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HardwareKinetic.IRON_TORSION_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HardwareKinetic.STEEL_TORSION_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(HardwareKinetic.TITANIUM_TORSION_BE.get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(HardwareKinetic.REINFORCED_CHAIN_DRIVE_BE.get())
                .factory(ShaftVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(HardwareKinetic.SPRING_TENSIONER_BE.get())
                .factory(ShaftVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(HardwareKinetic.PILLOW_BEARING_BE.get())
                .factory(ShaftVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(HardwareKinetic.IRON_TORSION_BE.get())
                .factory(ShaftVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(HardwareKinetic.STEEL_TORSION_BE.get())
                .factory(ShaftVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(HardwareKinetic.TITANIUM_TORSION_BE.get())
                .factory(ShaftVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
        });
    }
}
