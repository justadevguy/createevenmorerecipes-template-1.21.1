package com.more_recipes.even_more_recipes.travel.walk;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A step of an escalator: facing is uphill. Each step joins the next one diagonally, so one motor runs a whole flight. */
public class EscalatorBlock extends WalkwayBlock {

    private static final VoxelShape BASE = Block.box(0, 0, 0, 16, 8, 16);
    private static final VoxelShape NORTH = Shapes.or(BASE, Block.box(0, 8, 0, 16, 16, 8));
    private static final VoxelShape SOUTH = Shapes.or(BASE, Block.box(0, 8, 8, 16, 16, 16));
    private static final VoxelShape WEST = Shapes.or(BASE, Block.box(0, 8, 0, 8, 16, 16));
    private static final VoxelShape EAST = Shapes.or(BASE, Block.box(8, 8, 0, 16, 16, 16));

    public EscalatorBlock(Properties properties, double perRpm, double cap) {
        super(properties, perRpm, cap);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(HORIZONTAL_FACING);
        return switch (facing) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    @Override
    public BlockEntityType<? extends FlowBlockEntity> getBlockEntityType() {
        return Walks.ESCALATOR_BE.get();
    }
}
