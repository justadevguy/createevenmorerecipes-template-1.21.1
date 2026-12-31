package com.more_recipes.even_more_recipes.fluids.plastics;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A bowed acrylic window panel that faces the player who places it. */
public class CurvedWindowBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<CurvedWindowBlock> CODEC = simpleCodec(CurvedWindowBlock::new);

    private static final VoxelShape NORTH = Block.box(0, 0, 0, 16, 16, 5);
    private static final VoxelShape SOUTH = Block.box(0, 0, 11, 16, 16, 16);
    private static final VoxelShape WEST = Block.box(0, 0, 0, 5, 16, 16);
    private static final VoxelShape EAST = Block.box(11, 0, 0, 16, 16, 16);

    public CurvedWindowBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }
}
