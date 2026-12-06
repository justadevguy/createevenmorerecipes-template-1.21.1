package com.more_recipes.even_more_recipes.industry.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A guard rail along one edge of the block ({@code facing} is the edge it guards). It sits on the edge of the block
 * you click closest to (clicking a side face puts it on the edge touching that face), is 2 px thick, 1 block tall to
 * look at and 1.5 blocks tall to collide with, like a fence. It can be waterlogged.
 */
public class SteelRailingBlock extends Block implements SimpleWaterloggedBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape NORTH = Block.box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape SOUTH = Block.box(0, 0, 14, 16, 16, 16);
    private static final VoxelShape WEST = Block.box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape EAST = Block.box(14, 0, 0, 16, 16, 16);
    private static final VoxelShape NORTH_COLLISION = Block.box(0, 0, 0, 16, 24, 2);
    private static final VoxelShape SOUTH_COLLISION = Block.box(0, 0, 14, 16, 24, 16);
    private static final VoxelShape WEST_COLLISION = Block.box(0, 0, 0, 2, 24, 16);
    private static final VoxelShape EAST_COLLISION = Block.box(14, 0, 0, 16, 24, 16);

    public SteelRailingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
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

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_COLLISION;
            case WEST -> WEST_COLLISION;
            case EAST -> EAST_COLLISION;
            default -> NORTH_COLLISION;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Vec3 hit = context.getClickLocation();
        BlockPos pos = context.getClickedPos();
        double dx = hit.x - pos.getX(), dz = hit.z - pos.getZ();
        Direction edge = Direction.NORTH;
        double best = dz;
        if (1 - dz < best) { best = 1 - dz; edge = Direction.SOUTH; }
        if (dx < best) { best = dx; edge = Direction.WEST; }
        if (1 - dx < best) { edge = Direction.EAST; }
        FluidState fluid = context.getLevel().getFluidState(pos);
        return defaultBlockState().setValue(FACING, edge).setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getFluidState().isEmpty();
    }
}
