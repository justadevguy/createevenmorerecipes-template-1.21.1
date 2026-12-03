package com.more_recipes.even_more_recipes.parallel.client;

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
import net.minecraft.world.phys.Vec3;

/** The shaft plus a press head over each lane (used when Flywheel is off). */
public class ParallelPressRenderer extends KineticBlockEntityRenderer<MechanicalPressBlockEntity> {

    public ParallelPressRenderer(BlockEntityRendererProvider.Context context) {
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

        BlockState state = be.getBlockState();
        PressingBehaviour pressing = be.getPressingBehaviour();
        float headOffset = pressing.getRenderedHeadOffset(partialTicks) * pressing.mode.headOffset;
        for (Vec3 lane : ParallelPartials.laneOffsets(state)) {
            SuperByteBuffer head = CachedBuffers.partialFacing(ParallelPartials.pressHead(state), state, state.getValue(HORIZONTAL_FACING));
            head.translate(lane.x, lane.y - headOffset, lane.z)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));
        }
    }

    @Override
    protected BlockState getRenderedBlockState(MechanicalPressBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
