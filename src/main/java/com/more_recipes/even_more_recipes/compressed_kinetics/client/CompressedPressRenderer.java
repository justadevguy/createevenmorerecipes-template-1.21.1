package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Create's MechanicalPressRenderer with the recoloured head (used when Flywheel is off). */
public class CompressedPressRenderer extends KineticBlockEntityRenderer<MechanicalPressBlockEntity> {

    public CompressedPressRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalPressBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalPressBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;

        BlockState blockState = be.getBlockState();
        PressingBehaviour pressing = be.getPressingBehaviour();
        float headOffset = pressing.getRenderedHeadOffset(partialTicks) * pressing.mode.headOffset;

        SuperByteBuffer head = CachedBuffers.partialFacing(CompressedKineticPartials.PRESS_HEAD, blockState,
            blockState.getValue(HORIZONTAL_FACING));
        head.translate(0, -headOffset, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }

    @Override
    protected BlockState getRenderedBlockState(MechanicalPressBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
