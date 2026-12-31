package com.more_recipes.even_more_recipes.travel.walk;

import java.util.List;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Passes rotation to the step one up and ahead (and one down and behind) with the same facing. */
public class EscalatorBlockEntity extends FlowBlockEntity {

    public EscalatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private boolean isFlightNeighbour(BlockState own, BlockState other, BlockPos diff) {
        if (!(other.getBlock() instanceof EscalatorBlock)
            || other.getValue(EscalatorBlock.HORIZONTAL_FACING) != own.getValue(EscalatorBlock.HORIZONTAL_FACING))
            return false;
        Direction facing = own.getValue(EscalatorBlock.HORIZONTAL_FACING);
        return diff.equals(BlockPos.ZERO.relative(facing).above()) || diff.equals(BlockPos.ZERO.relative(facing, -1).below());
    }

    @Override
    public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
        Direction facing = state.getValue(EscalatorBlock.HORIZONTAL_FACING);
        neighbours.add(worldPosition.relative(facing).above());
        neighbours.add(worldPosition.relative(facing, -1).below());
        return neighbours;
    }

    @Override
    public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo, BlockPos diff,
            boolean connectedViaAxes, boolean connectedViaCogs) {
        return isFlightNeighbour(stateFrom, stateTo, diff) ? 1 : 0;
    }

    @Override
    public boolean isCustomConnection(KineticBlockEntity other, BlockState state, BlockState otherState) {
        return isFlightNeighbour(state, otherState, other.getBlockPos().subtract(worldPosition));
    }
}
