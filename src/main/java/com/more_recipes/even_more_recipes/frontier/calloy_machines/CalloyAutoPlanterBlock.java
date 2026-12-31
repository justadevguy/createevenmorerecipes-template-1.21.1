package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * Calloy Auto-Planter: kinetic 5x5 crop harvester and planter (shaft from bottom).
 */
public class CalloyAutoPlanterBlock extends KineticBlock implements IBE<CalloyAutoPlanterBlockEntity> {

    public CalloyAutoPlanterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            CalloyAutoPlanterBlockEntity be = getBlockEntity(level, pos);
            if (be != null)
                be.dropContents();
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<CalloyAutoPlanterBlockEntity> getBlockEntityClass() {
        return CalloyAutoPlanterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CalloyAutoPlanterBlockEntity> getBlockEntityType() {
        return CalloyMachines.AUTO_PLANTER_BE.get();
    }
}
