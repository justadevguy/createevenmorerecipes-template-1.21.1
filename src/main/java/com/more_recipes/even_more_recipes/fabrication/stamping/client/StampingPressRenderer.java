package com.more_recipes.even_more_recipes.fabrication.stamping.client;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPressBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Stamping Press's shaft and dropping head(s) with Flywheel off (one head per lane), and its recipe filter on top
 * (always).
 */
public class StampingPressRenderer extends KineticBlockEntityRenderer<StampingPressBlockEntity> {

    public StampingPressRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(StampingPressBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(StampingPressBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState state = be.getBlockState();
        Direction facing = state.getValue(HORIZONTAL_FACING);
        float drop = be.headOffset(partialTicks) * StampingPressBlockEntity.HEAD_DROP;
        for (int lane = 0; lane < be.laneCount(); lane++) {
            BlockPos offset = be.laneOffset(lane);
            CachedBuffers.partialFacing(StampingClient.headFor(state), state, facing)
                .translate(offset.getX(), offset.getY() - drop, offset.getZ())
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));
        }
    }

    @Override
    protected BlockState getRenderedBlockState(StampingPressBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
