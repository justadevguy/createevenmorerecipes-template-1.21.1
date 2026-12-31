package com.more_recipes.even_more_recipes.fluids.rubber;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client only: the bottom shaft of the rubber machines. */
public final class RubberClient {

    private RubberClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(RubberClient::registerRenderers);
        modEventBus.addListener(RubberClient::clientSetup);
    }

    @SuppressWarnings("unchecked")
    private static <BE extends com.simibubi.create.content.kinetics.base.KineticBlockEntity> BlockEntityType<BE> type(Object type) {
        return (BlockEntityType<BE>) type;
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var machine : RubberWorks.machines())
            event.registerBlockEntityRenderer(RubberClient.type(machine.type().get()), ShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var machine : RubberWorks.machines())
                SimpleBlockEntityVisualizer.builder(RubberClient.type(machine.type().get()))
                    .factory(SingleAxisRotatingVisual.of(AllPartialModels.SHAFT)).apply();
        });
    }
}
