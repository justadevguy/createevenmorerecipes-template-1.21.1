package com.more_recipes.even_more_recipes.traps.blocks;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Blast-resistant Sandbag / Hesco fortification barrier.
 */
public class FortificationBarrierBlock extends Block implements ProperWaterloggedBlock {

    public static final BooleanProperty WATERLOGGED = ProperWaterloggedBlock.WATERLOGGED;
    private static final VoxelShape HALF_NS = Block.box(0, 0, 3, 16, 12, 13);
    private static final VoxelShape HALF_EW = Block.box(3, 0, 0, 13, 12, 16);
    private static final VoxelShape FULL_SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public final boolean fullHeight;

    public FortificationBarrierBlock(boolean fullHeight, Properties properties) {
        super(properties);
        this.fullHeight = fullHeight;
        registerDefaultState(defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, WATERLOGGED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withWater(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite()), context);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return fluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        updateWater(level, state, pos);
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (fullHeight) {
            return FULL_SHAPE;
        }
        Direction.Axis axis = state.getValue(HorizontalDirectionalBlock.FACING).getAxis();
        return axis == Direction.Axis.Z ? HALF_NS : HALF_EW;
    }
}
