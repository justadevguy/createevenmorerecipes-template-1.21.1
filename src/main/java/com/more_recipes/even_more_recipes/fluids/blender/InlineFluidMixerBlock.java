package com.more_recipes.even_more_recipes.fluids.blender;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Inline Fluid Mixer: a pipe-like block along an {@code axis}. Design choice (documented in the guide): it is a
 * full block with fluid capabilities on all six faces, not a connecting pipe. The face at the POSITIVE end of the
 * axis is the outlet (drain only); the other five faces (the four sides and the negative end) are inlets (fill only).
 * Place it by clicking a face (the axis follows the face); a wrench turns the axis x -> y -> z.
 */
public class InlineFluidMixerBlock extends RotatedPillarBlock implements IBE<InlineFluidMixerBlockEntity>, IWrenchable {

    public InlineFluidMixerBlock(Properties properties) {
        super(properties);
    }

    /** The outlet face of a mixer with this state. */
    public static Direction outlet(BlockState state) {
        return Direction.fromAxisAndDirection(state.getValue(AXIS), Direction.AxisDirection.POSITIVE);
    }

    @Override
    public BlockState getRotatedBlockState(BlockState state, Direction targetedFace) {
        Direction.Axis next = switch (state.getValue(AXIS)) {
            case X -> Direction.Axis.Y;
            case Y -> Direction.Axis.Z;
            case Z -> Direction.Axis.X;
        };
        return state.setValue(AXIS, next);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<InlineFluidMixerBlockEntity> getBlockEntityClass() {
        return InlineFluidMixerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends InlineFluidMixerBlockEntity> getBlockEntityType() {
        return Blender.MIXER.type().get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
