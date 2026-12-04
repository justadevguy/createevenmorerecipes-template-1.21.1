package com.more_recipes.even_more_recipes.parallel.press;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's press, 3 lanes wide: the shaft runs along {@code HORIZONTAL_FACING} and the row across it, so side parts
 * never block the shaft.
 */
public class ParallelPressBlock extends MechanicalPressBlock implements ParallelRow {

    /** Stress per RPM compared to Create's press (three presses' worth). */
    public static final double STRESS_MULTIPLIER = 3;

    /** Parallel, Routed or Compressed Parallel; each has its own block entity type. */
    public final ParallelTier tier;

    public ParallelPressBlock(Properties properties, ParallelTier tier) {
        super(properties);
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

    /** Turning it with a wrench would leave the side parts behind. */
    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    /** Routed tiers: a wrench click opens the middle lane's route screen (rotation is disabled anyway). */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tier.routed())
            return RoutedMachines.wrench(context, context.getClickedPos(), LaneBasins.MIDDLE);
        return super.onWrenched(state, context);
    }

    @Override
    public BlockEntityType<? extends MechanicalPressBlockEntity> getBlockEntityType() {
        return tier.pick(ParallelMachines.PRESS_BE, ParallelMachines.ROUTED_PRESS_BE, ParallelMachines.COMPRESSED_PRESS_BE).get();
    }
}
