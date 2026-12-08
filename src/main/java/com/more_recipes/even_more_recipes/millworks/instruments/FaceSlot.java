package com.more_recipes.even_more_recipes.millworks.instruments;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A value box (or one of two Redstone Link frequency slots) on the front face of a horizontal-facing block. The position is
 * given for a block facing NORTH (front plane at {@code frontZ} pixels, x and y in pixels) and turned with the block.
 */
final class FaceSlot extends ValueBoxTransform.Dual {

    private final float x, y, frontZ, slotScale;

    FaceSlot(boolean first, float x, float y, float frontZ, float slotScale) {
        super(first);
        this.x = x;
        this.y = y;
        this.frontZ = frontZ;
        this.slotScale = slotScale;
        this.scale = slotScale;
    }

    private static Direction facing(BlockState state) {
        return state.hasProperty(HorizontalDirectionalBlock.FACING) ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }

    @Override
    public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
        return VecHelper.rotateCentered(VecHelper.voxelSpace(x, y, frontZ - 0.01f),
            AngleHelper.horizontalAngle(facing(state).getOpposite()), Axis.Y);
    }

    @Override
    public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
        TransformStack.of(ms).rotateYDegrees(AngleHelper.horizontalAngle(facing(state)) + 180);
    }

    @Override
    public float getScale() {
        return slotScale;
    }
}
