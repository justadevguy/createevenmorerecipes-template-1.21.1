package com.more_recipes.even_more_recipes.redstone.still;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.ParallelTier;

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

/**
 * The Parallel and Routed Mercury Stills: a row of three Mercury Stills across the {@link #ROW} axis. This block is the
 * master in the middle, the only one that needs a heater below it; a {@link StillLaneBlock} stands on each side and
 * uses the master's heat level. Every lane is a whole Still with its own tanks. Break-together, no wrench rotation.
 * On the Routed tier a wrench click on a lane (or the master) sets the side that part can be drained from.
 */
public class ParallelStillBlock extends MercuryStillBlock {

    /** The row's horizontal axis (blockstate key {@code axis}). */
    public static final EnumProperty<Direction.Axis> ROW = BlockStateProperties.HORIZONTAL_AXIS;

    public final ParallelTier tier;
    private final Supplier<? extends Block> lane;

    public ParallelStillBlock(Properties properties, ParallelTier tier,
                              Supplier<BlockEntityType<? extends MercuryStillBlockEntity>> type, Supplier<? extends Block> lane) {
        super(properties, type);
        this.tier = tier;
        this.lane = lane;
        registerDefaultState(defaultBlockState().setValue(ROW, Direction.Axis.X));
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
        Direction.Axis row = context.getHorizontalDirection().getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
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
                .setValue(StillLaneBlock.ROW, row).setValue(StillLaneBlock.POSITIVE, side > 0), 3);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            Direction.Axis row = state.getValue(ROW);
            for (int side : new int[] {-1, 1}) {
                BlockPos part = pos.relative(row, side);
                BlockState partState = level.getBlockState(part);
                if (partState.is(lane.get()) && StillLaneBlock.masterPos(partState, part).equals(pos))
                    level.removeBlock(part, false);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    /** Turning it with a wrench would leave the side lanes behind. */
    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tier.routed())
            return ParallelStillBlockEntity.wrenchOutputSide(context, context.getClickedPos());
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }
}
