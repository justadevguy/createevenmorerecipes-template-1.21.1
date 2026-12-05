package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.press.ParallelPressBlock;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Trip Hammer, 3 lanes wide (Parallel, Routed and Compressed Parallel tiers), placed like the Parallel Press: the
 * shaft runs along {@code HORIZONTAL_FACING} and the row across it, with a {@code ParallelPartBlock} on each side.
 * Each lane works the Trip Anvil two blocks under it; one shared stroke strikes every lane with work.
 * <p>
 * The side faces are taken by the parts, so a click on the TOP face (outside the filter slot) swaps the held item with
 * the supply slot, and the parts pass items and oil to the master. Wrench: a fitted Grinding Wheel comes off first;
 * otherwise a Routed tier opens the middle lane's route (the parts open theirs), and rotation is disabled.
 */
public class ParallelTripHammerBlock extends TripHammerBlock implements ParallelRow {

    /** Stress per RPM compared to the Trip Hammer (three hammers' worth, like the Parallel Press). */
    public static final double STRESS_MULTIPLIER = ParallelPressBlock.STRESS_MULTIPLIER;

    public final ParallelTier tier;

    public ParallelTripHammerBlock(Properties properties, ParallelTier tier) {
        super(properties, tier.compressed());
        this.tier = tier;
    }

    @Override
    public ParallelTier tier() {
        return tier;
    }

    @Override
    public Direction.Axis rowAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null || !ParallelRow.canPlaceParts(context.getLevel(), context.getClickedPos(), rowAxis(state)))
            return null;
        return state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide && !oldState.is(this))
            ParallelRow.placeParts(level, pos, rowAxis(state));
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()))
            ParallelRow.removeParts(level, pos, rowAxis(state));
        super.onRemove(state, level, pos, newState, isMoving);
    }

    /** The side faces belong to the parts: the top face swaps the supply instead. */
    @Override
    protected boolean isSupplyFace(BlockState state, Direction face) {
        return face == Direction.UP;
    }

    /** Turning it with a wrench would leave the side parts behind. */
    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tier.routed() && !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof TripHammerBlockEntity hammer
            && hammer.head() != HammerHeads.HAMMER))
            return RoutedMachines.wrench(context, context.getClickedPos(), LaneBasins.MIDDLE);
        return super.onWrenched(state, context);
    }

    @Override
    public BlockEntityType<? extends TripHammerBlockEntity> getBlockEntityType() {
        return HammerTiers.parallelType(tier);
    }
}
