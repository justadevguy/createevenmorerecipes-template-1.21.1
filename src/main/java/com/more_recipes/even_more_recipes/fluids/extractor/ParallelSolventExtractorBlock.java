package com.more_recipes.even_more_recipes.fluids.extractor;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Master (middle) block of the Parallel and Routed Solvent Extractors. */
public class ParallelSolventExtractorBlock extends SolventExtractorBlock {

    public static final EnumProperty<Direction.Axis> ROW = BlockStateProperties.HORIZONTAL_AXIS;
    public static final double STRESS_MULTIPLIER = 3;

    public final ParallelTier tier;
    private final Supplier<? extends BlockEntityType<? extends SolventExtractorBlockEntity>> type;
    private final Supplier<? extends Block> lane;

    public ParallelSolventExtractorBlock(Properties properties, ParallelTier tier,
                                         Supplier<? extends BlockEntityType<? extends SolventExtractorBlockEntity>> type,
                                         Supplier<? extends Block> lane) {
        super(properties, false);
        this.tier = tier;
        this.type = type;
        this.lane = lane;
        registerDefaultState(defaultBlockState().setValue(ROW, Direction.Axis.X));
    }

    @Override
    public BlockEntityType<? extends SolventExtractorBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ROW));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.axis(state, ROW, rotation);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis row = context.getHorizontalDirection().getAxis() == Direction.Axis.X
            ? Direction.Axis.Z : Direction.Axis.X;
        for (int side : new int[] {-1, 1})
            if (!context.getLevel().getBlockState(context.getClickedPos().relative(row, side)).canBeReplaced())
                return null;
        return defaultBlockState().setValue(ROW, row);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (level.isClientSide || oldState.is(this))
            return;
        Direction.Axis row = state.getValue(ROW);
        for (int side : new int[] {-1, 1})
            level.setBlock(pos.relative(row, side), lane.get().defaultBlockState()
                .setValue(SolventExtractorLaneBlock.ROW, row)
                .setValue(SolventExtractorLaneBlock.POSITIVE, side > 0), 3);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            Direction.Axis row = state.getValue(ROW);
            for (int side : new int[] {-1, 1}) {
                BlockPos part = pos.relative(row, side);
                BlockState partState = level.getBlockState(part);
                if (partState.is(lane.get()) && SolventExtractorLaneBlock.masterPos(partState, part).equals(pos))
                    level.removeBlock(part, false);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tier.routed())
            return RoutedMachines.wrench(context, context.getClickedPos(), LaneBasins.MIDDLE);
        return InteractionResult.PASS;
    }
}
