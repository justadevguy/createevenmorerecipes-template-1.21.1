package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import com.mojang.serialization.MapCodec;

/**
 * Calloy Hopper-Sorter: pulls from above, routes filter-matching items to {@code FACING} and everything else down.
 */
public class CalloyHopperSorterBlock extends HorizontalDirectionalBlock implements IBE<CalloyHopperSorterBlockEntity>, IWrenchable {

    public static final MapCodec<CalloyHopperSorterBlock> CODEC = simpleCodec(CalloyHopperSorterBlock::new);

    public CalloyHopperSorterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            CalloyHopperSorterBlockEntity be = getBlockEntity(level, pos);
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
    public Class<CalloyHopperSorterBlockEntity> getBlockEntityClass() {
        return CalloyHopperSorterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CalloyHopperSorterBlockEntity> getBlockEntityType() {
        return CalloyMachines.HOPPER_SORTER_BE.get();
    }
}
