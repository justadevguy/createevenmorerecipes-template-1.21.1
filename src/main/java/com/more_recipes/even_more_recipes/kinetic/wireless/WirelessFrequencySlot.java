package com.more_recipes.even_more_recipes.kinetic.wireless;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The two frequency slots, lying on the casing's top deck ({@link KineticWirelessBlock#DECK} pixels up) on either side
 * of the antenna, along the shaft. Sized like Create's Redstone Link slots.
 */
public class WirelessFrequencySlot extends ValueBoxTransform.Dual {

    public WirelessFrequencySlot(boolean first) {
        super(first);
    }

    private static Axis axis(BlockState state) {
        return state.hasProperty(KineticWirelessBlock.HORIZONTAL_AXIS) ? state.getValue(KineticWirelessBlock.HORIZONTAL_AXIS) : Axis.X;
    }

    @Override
    public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
        float along = isFirst() ? 3f : 13f;
        float y = KineticWirelessBlock.DECK + 0.05f;
        return axis(state) == Axis.X ? VecHelper.voxelSpace(along, y, 8) : VecHelper.voxelSpace(8, y, 16 - along);
    }

    @Override
    public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
        float yRot = axis(state) == Axis.X ? 90 : 180;
        TransformStack.of(ms)
            .rotateYDegrees(yRot)
            .rotateXDegrees(90);
    }

    @Override
    public float getScale() {
        return .4975f;
    }
}
