package com.more_recipes.even_more_recipes.ore_processing.autoclave.client;

import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.Autoclaves;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Autoclave's shaft: Create's half shaft sticking out of the top, drawn by a renderer (Flywheel off) or a visual
 * (Flywheel on). The half shaft model points south, so it is turned to point up.
 */
public final class AutoclaveClient {

    private AutoclaveClient() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Autoclaves.AUTOCLAVE_BE.get(), AutoclaveRenderer::new);
        event.registerBlockEntityRenderer(Autoclaves.COMPRESSED_AUTOCLAVE_BE.get(), AutoclaveRenderer::new);
    }

    public static void registerVisuals() {
        for (var type : java.util.List.of(Autoclaves.AUTOCLAVE_BE.get(), Autoclaves.COMPRESSED_AUTOCLAVE_BE.get()))
            SimpleBlockEntityVisualizer.builder(type)
                .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true)
                .apply();
    }

    public static class AutoclaveRenderer extends KineticBlockEntityRenderer<AutoclaveBlockEntity> {

        public AutoclaveRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(AutoclaveBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
        }
    }
}
