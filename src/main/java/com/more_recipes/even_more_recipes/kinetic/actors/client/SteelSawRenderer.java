package com.more_recipes.even_more_recipes.kinetic.actors.client;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawRenderer;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Create's saw renderer (blade, items on the saw, filter slot) with the steel blade models. */
public class SteelSawRenderer extends SawRenderer {

    public SteelSawRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderBlade(SawBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
        BlockState blockState = be.getBlockState();
        float speed = be.getSpeed();
        boolean horizontal = SawBlock.isHorizontal(blockState);
        PartialModel partial;
        if (speed > 0)
            partial = horizontal ? SteelActorsClient.SAW_BLADE_HORIZONTAL_ACTIVE : SteelActorsClient.SAW_BLADE_VERTICAL_ACTIVE;
        else if (speed < 0)
            partial = horizontal ? SteelActorsClient.SAW_BLADE_HORIZONTAL_REVERSED : SteelActorsClient.SAW_BLADE_VERTICAL_REVERSED;
        else
            partial = horizontal ? SteelActorsClient.SAW_BLADE_HORIZONTAL_INACTIVE : SteelActorsClient.SAW_BLADE_VERTICAL_INACTIVE;

        SuperByteBuffer superBuffer = CachedBuffers.partialFacing(partial, blockState);
        if (!horizontal && blockState.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE))
            superBuffer.rotateCentered(AngleHelper.rad(90), Direction.UP);
        superBuffer.color(0xFFFFFF)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }

    /** SawRenderer.renderInContraption with the steel blades. */
    public static void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffer) {
        BlockState state = context.state;
        Direction facing = state.getValue(SawBlock.FACING);

        Vec3 facingVec = Vec3.atLowerCornerOf(facing.getNormal());
        facingVec = context.rotation.apply(facingVec);
        Direction closestToFacing = Direction.getNearest(facingVec.x, facingVec.y, facingVec.z);

        boolean horizontal = closestToFacing.getAxis().isHorizontal();
        boolean backwards = VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite());
        boolean moving = context.getAnimationSpeed() != 0;
        boolean shouldAnimate =
            (context.contraption.stalled && horizontal) || (!context.contraption.stalled && !backwards && moving);

        boolean sawHorizontal = SawBlock.isHorizontal(state);
        PartialModel partial;
        if (shouldAnimate)
            partial = sawHorizontal ? SteelActorsClient.SAW_BLADE_HORIZONTAL_ACTIVE : SteelActorsClient.SAW_BLADE_VERTICAL_ACTIVE;
        else
            partial = sawHorizontal ? SteelActorsClient.SAW_BLADE_HORIZONTAL_INACTIVE : SteelActorsClient.SAW_BLADE_VERTICAL_INACTIVE;
        SuperByteBuffer superBuffer = CachedBuffers.partial(partial, state);

        superBuffer.transform(matrices.getModel())
            .center()
            .rotateYDegrees(AngleHelper.horizontalAngle(facing))
            .rotateXDegrees(AngleHelper.verticalAngle(facing));

        if (!sawHorizontal)
            superBuffer.rotateZDegrees(state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE) ? 90 : 0);

        superBuffer.uncenter()
            .light(LevelRenderer.getLightColor(renderWorld, context.localPos))
            .useLevelLight(context.world, matrices.getWorld())
            .renderInto(matrices.getViewProjection(), buffer.getBuffer(RenderType.cutoutMipped()));
    }
}
