package com.more_recipes.even_more_recipes.fluids2.hydraulics.client;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.press.HydrostaticPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Create's MechanicalPressRenderer without the shaft (used when Flywheel is off): only the head. */
public class HydrostaticPressRenderer extends SafeBlockEntityRenderer<MechanicalPressBlockEntity> {

    public HydrostaticPressRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public boolean shouldRenderOffScreen(MechanicalPressBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalPressBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState blockState = be.getBlockState();
        PressingBehaviour pressing = be.getPressingBehaviour();
        float headOffset = pressing.getRenderedHeadOffset(partialTicks) * pressing.mode.headOffset;
        boolean compressed = ((HydrostaticPressBlock) blockState.getBlock()).multiplier() > 3;
        SuperByteBuffer head = CachedBuffers.partialFacing(
            compressed ? HydraulicsPartials.COMPRESSED_PRESS_HEAD : HydraulicsPartials.PRESS_HEAD, blockState,
            blockState.getValue(HORIZONTAL_FACING));
        head.translate(0, -headOffset, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }
}
