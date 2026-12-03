package com.more_recipes.even_more_recipes.parallel.client;

import static com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;
import static com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Create's deployer renderer for the middle lane, plus the held item (and, without Flywheel, the pole and hand) at
 * each side lane.
 */
public class ParallelDeployerRenderer extends DeployerRenderer {

    public ParallelDeployerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(DeployerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(DeployerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        boolean flywheel = VisualizationManager.supportsVisualization(be.getLevel());
        BlockState state = be.getBlockState();
        Vec3 hand = getHandOffset(be, partialTicks, state);
        Vec3[] lanes = ParallelPartials.laneOffsets(state);
        for (Vec3 lane : lanes) {
            if (lane.equals(Vec3.ZERO))
                continue;
            ms.pushPose();
            ms.translate(lane.x, lane.y, lane.z);
            renderItem(be, partialTicks, ms, buffer, light, overlay);
            if (!flywheel) {
                VertexConsumer vb = buffer.getBuffer(RenderType.solid());
                SuperByteBuffer pole = CachedBuffers.partial(AllPartialModels.DEPLOYER_POLE, state);
                SuperByteBuffer handModel = CachedBuffers.partial(be.getHandPose(), state);
                orient(pole.translate(hand.x, hand.y, hand.z), state, true).light(light).renderInto(ms, vb);
                orient(handModel.translate(hand.x, hand.y, hand.z), state, false).light(light).renderInto(ms, vb);
            }
            ms.popPose();
        }
    }

    /** Create's private {@code DeployerRenderer.transform}. */
    private static SuperByteBuffer orient(SuperByteBuffer buffer, BlockState state, boolean axisDirectionMatters) {
        Direction facing = state.getValue(FACING);
        float yRot = AngleHelper.horizontalAngle(facing);
        float xRot = facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0;
        float zRot = axisDirectionMatters && (state.getValue(AXIS_ALONG_FIRST_COORDINATE) ^ facing.getAxis() == Direction.Axis.Z) ? 90 : 0;
        buffer.rotateCentered((float) (yRot / 180 * Math.PI), Direction.UP);
        buffer.rotateCentered((float) (xRot / 180 * Math.PI), Direction.EAST);
        buffer.rotateCentered((float) (zRot / 180 * Math.PI), Direction.SOUTH);
        return buffer;
    }
}
