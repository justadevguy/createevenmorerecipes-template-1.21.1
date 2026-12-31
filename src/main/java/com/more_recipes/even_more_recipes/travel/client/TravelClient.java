package com.more_recipes.even_more_recipes.travel.client;

import com.more_recipes.even_more_recipes.travel.station.Stations;
import com.more_recipes.even_more_recipes.travel.walk.Walks;
import com.more_recipes.even_more_recipes.travel.Travel;

import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import com.more_recipes.even_more_recipes.travel.rope.Ropeways;
import com.more_recipes.even_more_recipes.travel.zip.Ziplines;
import net.neoforged.bus.api.IEventBus;
import com.more_recipes.even_more_recipes.travel.launch.Launchers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the fast travel blocks. */
public final class TravelClient {

    private TravelClient() {}

    public static void init(IEventBus modEventBus) {
        FlightClient.init(modEventBus);
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
            event.registerEntityRenderer(Travel.SEAT_ENTITY.get(), RiderSeatRenderer::new));
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(Ziplines.RIDE.get(), ZiplineRideRenderer::new);
            event.registerBlockEntityRenderer(Ziplines.ANCHOR_BE.get(), CableAnchorRenderer::new);
            event.registerBlockEntityRenderer(Ziplines.WINCH_BE.get(), ShaftRenderer::new);
            event.registerEntityRenderer(Launchers.RIDE.get(), NoopRenderer::new);
            event.registerEntityRenderer(Walks.TUBE_RIDE.get(), NoopRenderer::new);
            event.registerBlockEntityRenderer(Launchers.CANNON_BE.get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(Launchers.VENT_BE.get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(Stations.SIGNPOST_BE.get(), SignpostRenderer::new);
            event.registerEntityRenderer(Ropeways.CAR.get(), RopewayCarRenderer::new);
            event.registerBlockEntityRenderer(Ropeways.TOWER_BE.get(), CableAnchorRenderer::new);
            event.registerBlockEntityRenderer(Ropeways.DRIVE_BE.get(), RopewayDriveRenderer::new);
            event.registerBlockEntityRenderer(Ropeways.COMPRESSED_DRIVE_BE.get(), RopewayDriveRenderer::new);
        });
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() ->
            SimpleBlockEntityVisualizer.builder(Ziplines.WINCH_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply()));
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Launchers.CANNON_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(Launchers.VENT_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();
        }));
        // The drive's renderer also draws the cars, so it stays on beside the shaft visual.
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Ropeways.DRIVE_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> false)
                .apply();
            SimpleBlockEntityVisualizer.builder(Ropeways.COMPRESSED_DRIVE_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> false)
                .apply();
        }));
    }
}
