package com.more_recipes.even_more_recipes.workshop.trip_hammer.client;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** The Trip Hammer's shaft and dropping head (Flywheel off), and its recipe filter on top (always). */
public class TripHammerRenderer extends KineticBlockEntityRenderer<TripHammerBlockEntity> {

    public TripHammerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(TripHammerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(TripHammerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState state = be.getBlockState();
        float drop = be.headOffset(partialTicks) * TripHammerBlockEntity.HEAD_DROP;
        CachedBuffers.partialFacing(TripHammerClient.HEAD, state, state.getValue(HORIZONTAL_FACING))
            .translate(0, -drop, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }

    @Override
    protected BlockState getRenderedBlockState(TripHammerBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
