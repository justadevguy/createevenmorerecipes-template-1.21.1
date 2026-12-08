package com.more_recipes.even_more_recipes.quartz.ender;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Ender Relay's two frequency slots (sized like Create's Redstone Link slots). A relay that faces sideways carries
 * them on its top face, side by side across the facing; one that faces up or down carries them on its north face.
 */
public class EnderRelaySlot extends ValueBoxTransform.Dual {

    public EnderRelaySlot(boolean first) {
        super(first);
    }

    private static Direction facing(BlockState state) {
        return state.hasProperty(DirectionalKineticBlock.FACING) ? state.getValue(DirectionalKineticBlock.FACING) : Direction.SOUTH;
    }

    @Override
    public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
        float along = isFirst() ? 3f : 13f;
        Direction facing = facing(state);
        if (facing.getAxis() == Axis.Y)
            return VecHelper.voxelSpace(along, 8, -0.05f);
        return facing.getAxis() == Axis.Z ? VecHelper.voxelSpace(along, 16.05f, 8) : VecHelper.voxelSpace(8, 16.05f, 16 - along);
    }

    @Override
    public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
        Direction facing = facing(state);
        if (facing.getAxis() == Axis.Y)
            return;
        TransformStack.of(ms)
            .rotateYDegrees(facing.getAxis() == Axis.Z ? 90 : 180)
            .rotateXDegrees(90);
    }

    @Override
    public float getScale() {
        return .4975f;
    }
}
