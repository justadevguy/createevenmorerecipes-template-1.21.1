package com.more_recipes.even_more_recipes.millworks.conveyance.client;

import com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.logistics.chute.ChuteRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of M7b: Create's chute renderer for the Steel Chute, the Bucket Elevator's moving buckets and shaft
 * ({@link BucketElevatorRenderer}), and the powered Roller Conveyor's spinning drum ({@link PoweredRollerRenderer}, a plain
 * renderer, so it needs no Flywheel visual).
 */
public final class ConveyanceClient {

    public static final PartialModel ROLLER_DRUM = SpinningPartRenderer.partial("millworks/roller_drum");

    private ConveyanceClient() {}

    /** Must run during client mod construction, before models load; binds its own listeners. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ConveyanceClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Conveyance.STEEL_CHUTE_BE.get(), ChuteRenderer::new);
        event.registerBlockEntityRenderer(Conveyance.BUCKET_ELEVATOR_BE.get(), BucketElevatorRenderer::new);
        event.registerBlockEntityRenderer(Conveyance.COMPRESSED_BUCKET_ELEVATOR_BE.get(), BucketElevatorRenderer::new);
        event.registerBlockEntityRenderer(Conveyance.POWERED_ROLLER_CONVEYOR_BE.get(), PoweredRollerRenderer::new);
    }
}
