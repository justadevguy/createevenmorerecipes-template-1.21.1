package com.more_recipes.even_more_recipes.millworks.conveyance.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.more_recipes.even_more_recipes.millworks.conveyance.PoweredRollerConveyorBlockEntity;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The powered Roller Conveyor's spinning roller. The conveyor is only half a block tall, so the roller (a drum modelled along
 * X, centred in the block) is lowered by a quarter block after it is spun about the block's centre axis. A plain renderer:
 * it runs with or without Flywheel.
 */
public class PoweredRollerRenderer extends SafeBlockEntityRenderer<PoweredRollerConveyorBlockEntity> {

    public PoweredRollerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected void renderSafe(PoweredRollerConveyorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        BlockState state = be.getBlockState();
        Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
        float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), axis);
        SuperByteBuffer drum = CachedBuffers.partial(ConveyanceClient.ROLLER_DRUM, state);
        drum.light(light);
        drum.rotateCentered(angle, Direction.get(AxisDirection.POSITIVE, axis));
        if (axis == Axis.Z)
            drum.rotateCentered((float) (Math.PI / 2), Direction.UP);
        ms.pushPose();
        ms.translate(0, -0.25, 0);
        drum.renderInto(ms, buffer.getBuffer(RenderType.solid()));
        ms.popPose();
    }
}
