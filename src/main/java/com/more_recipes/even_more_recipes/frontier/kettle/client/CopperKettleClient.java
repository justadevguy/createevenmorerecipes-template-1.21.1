package com.more_recipes.even_more_recipes.frontier.kettle.client;

import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlock;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlockEntity;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettles;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Copper Kettle's half shaft out of its back (a renderer when Flywheel is off, a visual when it is on). */
public final class CopperKettleClient {

    private CopperKettleClient() {}

    /** From the client mod constructor; binds its own renderer and visual listeners. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CopperKettleClient::registerRenderers);
        modEventBus.addListener(CopperKettleClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CopperKettles.COPPER_KETTLE_BE.get(), KettleShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        // Create's SHAFT_HALF model points south: Flywheel turns it to the back face.
        SimpleBlockEntityVisualizer.builder(CopperKettles.COPPER_KETTLE_BE.get())
            .factory(OrientedRotatingVisual.backHorizontal(AllPartialModels.SHAFT_HALF))
            .skipVanillaRender(be -> true)
            .apply();
    }

    private static class KettleShaftRenderer extends KineticBlockEntityRenderer<CopperKettleBlockEntity> {

        KettleShaftRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(CopperKettleBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state,
                state.getValue(CopperKettleBlock.FACING).getOpposite());
        }
    }
}
