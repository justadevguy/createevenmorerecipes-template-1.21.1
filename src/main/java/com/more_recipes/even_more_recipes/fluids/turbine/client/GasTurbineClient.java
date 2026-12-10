package com.more_recipes.even_more_recipes.fluids.turbine.client;

import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlock;
import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbines;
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

/** Client rendering for the Gas Turbine and Compressed Gas Turbine (half-shaft out of the back). */
public final class GasTurbineClient {

    private GasTurbineClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GasTurbineClient::registerRenderers);
        modEventBus.addListener(GasTurbineClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GasTurbines.BE.get(), TurbineShaftRenderer::new);
        event.registerBlockEntityRenderer(GasTurbines.COMPRESSED_BE.get(), TurbineShaftRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(GasTurbines.BE.get())
                .factory(OrientedRotatingVisual.backHorizontal(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true).apply();
            SimpleBlockEntityVisualizer.builder(GasTurbines.COMPRESSED_BE.get())
                .factory(OrientedRotatingVisual.backHorizontal(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true).apply();
        });
    }

    private static final class TurbineShaftRenderer extends KineticBlockEntityRenderer<GasTurbineBlockEntity> {

        TurbineShaftRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(GasTurbineBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state,
                state.getValue(GasTurbineBlock.FACING).getOpposite());
        }
    }
}
