package com.more_recipes.even_more_recipes.redstone.infuser;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.press.ParallelPressBlock;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Parallel and Routed Charge Infusers: a row of three Charge Infusers. This block is the master in the middle (the
 * one the shaft turns); a {@link ChargeInfuserLaneBlock} stands on each side. The shaft runs along {@code axis} (as on
 * the plain infuser) and the row runs across it, so the lanes never block the shaft: {@link #rowAxis}. Every lane is a
 * full Charge Infuser with its own inventory, working at the master's speed. Break-together, no wrench rotation. On the
 * Routed tier a wrench click opens the route of the lane it hits.
 */
public class ParallelChargeInfuserBlock extends ChargeInfuserBlock {

    /** Stress per RPM compared to one Charge Infuser (three infusers' worth, like the Parallel Press). */
    public static final double STRESS_MULTIPLIER = ParallelPressBlock.STRESS_MULTIPLIER;

    public final ParallelTier tier;
    private final Supplier<? extends Block> lane;

    public ParallelChargeInfuserBlock(Properties properties, ParallelTier tier,
                                      Supplier<? extends BlockEntityType<? extends ChargeInfuserBlockEntity>> type,
                                      Supplier<? extends Block> lane) {
        super(properties, false, type);
        this.tier = tier;
        this.lane = lane;
    }

    /** The row's axis: the horizontal one across the shaft. */
    public static Axis rowAxis(BlockState state) {
        return state.getValue(AXIS) == Axis.X ? Axis.Z : Axis.X;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null)
            return null;
        Axis row = rowAxis(state);
        for (int side : new int[] {-1, 1})
            if (!context.getLevel().getBlockState(context.getClickedPos().relative(row, side)).canBeReplaced())
                return null;
        return state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (level.isClientSide || oldState.is(this))
            return;
        Axis row = rowAxis(state);
        for (int side : new int[] {-1, 1})
            level.setBlock(pos.relative(row, side), lane.get().defaultBlockState()
                .setValue(AXIS, state.getValue(AXIS)).setValue(ChargeInfuserLaneBlock.POSITIVE, side > 0), 3);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            Axis row = rowAxis(state);
            for (int side : new int[] {-1, 1}) {
                BlockPos part = pos.relative(row, side);
                BlockState partState = level.getBlockState(part);
                if (partState.is(lane.get()) && ChargeInfuserLaneBlock.masterPos(partState, part).equals(pos))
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
            return RoutedMachines.wrench(context, context.getClickedPos(), LaneBasins.MIDDLE);
        return super.onWrenched(state, context);
    }
}
