package com.more_recipes.even_more_recipes.travel.walk;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A glass tube riders are fired through between {@link TubeStationBlock}s. Solid to walkers: you get in at a station. */
public class PassengerTubeBlock extends Block {

    public PassengerTubeBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (var property : PipeBlock.PROPERTY_BY_DIRECTION.values())
            state = state.setValue(property, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PipeBlock.PROPERTY_BY_DIRECTION.values().forEach(builder::add);
    }

    /** Whether a tube joins the block on its {@code side}. A station takes tubes on every face but its bottom. */
    static boolean joins(BlockState neighbour, Direction side) {
        return neighbour.getBlock() instanceof PassengerTubeBlock
            || neighbour.getBlock() instanceof TubeStationBlock && side != Direction.UP;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.values())
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side),
                joins(context.getLevel().getBlockState(context.getClickedPos().relative(side)), side));
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level,
            BlockPos pos, BlockPos neighbourPos) {
        return state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), joins(neighbour, side));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }
}
