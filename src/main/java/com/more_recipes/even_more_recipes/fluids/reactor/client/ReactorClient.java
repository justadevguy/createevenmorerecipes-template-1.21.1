package com.more_recipes.even_more_recipes.fluids.reactor.client;

import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.reactor.Reactors;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Chemical Reactor's shaft: Create's half shaft sticking out of the top (renderer, or a Flywheel visual). */
public final class ReactorClient {

    private ReactorClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ReactorClient::registerRenderers);
        modEventBus.addListener(ReactorClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Reactors.REACTOR_BE.get(), ReactorRenderer::new);
        event.registerBlockEntityRenderer(Reactors.COMPRESSED_REACTOR_BE.get(), ReactorRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CHEMICAL_REACTOR.type().get(), ReactorRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(Reactors.REACTOR_BE.get())
                .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(Reactors.COMPRESSED_REACTOR_BE.get())
                .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CHEMICAL_REACTOR.type().get())
                .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true)
                .apply();
        });
    }

    public static class ReactorRenderer extends KineticBlockEntityRenderer<ReactorBlockEntity> {

        public ReactorRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(ReactorBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
        }
    }
}
