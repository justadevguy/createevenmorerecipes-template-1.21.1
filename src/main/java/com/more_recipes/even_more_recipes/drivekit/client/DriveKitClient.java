package com.more_recipes.even_more_recipes.drivekit.client;

import com.more_recipes.even_more_recipes.drivekit.DriveKit;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Create's split shaft, as on its Gearshift, for every drive of the table. */
public final class DriveKitClient {

    private DriveKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            for (var drive : DriveKit.all())
                event.registerBlockEntityRenderer(drive.type(), SplitShaftRenderer::new);
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> {
            for (var drive : DriveKit.all())
                SimpleBlockEntityVisualizer.builder(drive.type())
                    .factory(SplitShaftVisual::new)
                    .skipVanillaRender(be -> true)
                    .apply();
        });
    }
}
