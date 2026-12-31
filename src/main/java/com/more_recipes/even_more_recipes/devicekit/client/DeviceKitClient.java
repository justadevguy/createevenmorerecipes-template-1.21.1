package com.more_recipes.even_more_recipes.devicekit.client;

import com.more_recipes.even_more_recipes.devicekit.DeviceKit;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The shaft of every turning DeviceKit block. */
public final class DeviceKitClient {

    private DeviceKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> forTypes(type ->
            event.registerBlockEntityRenderer(type, ShaftRenderer::new)));
        modEventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() -> forTypes(type ->
            SimpleBlockEntityVisualizer.builder(type)
                .factory((ctx, be, tick) -> new SingleAxisRotatingVisual<>(ctx, be, tick, Models.partial(AllPartialModels.SHAFT)))
                .apply())));
    }

    private interface TypeAction {
        void accept(BlockEntityType<? extends KineticBlockEntity> type);
    }

    @SuppressWarnings("unchecked")
    private static void forTypes(TypeAction action) {
        for (var kit : DeviceKit.turning())
            for (var machine : kit.machines())
                action.accept((BlockEntityType<? extends KineticBlockEntity>) machine.type().get());
    }
}
