package com.more_recipes.even_more_recipes.oilworks.units;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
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

/**
 * The master (middle machine, the one the shaft turns, on its top) of a Parallel / Routed row of a kinetic chemistry
 * machine (Fluid Catalytic Cracker, Fuel Blending Tank): a row of three full machines across the {@link #ROW} axis
 * (blockstate key {@code axis}); a {@link ChemRowLaneBlock} stands on each side. Same pattern as the Parallel Chemical
 * Reactor. Break-together, no wrench rotation; on the Routed tier a wrench click opens the route of the lane it hits.
 */
public class ChemRowBlock extends ChemKineticBlock<ChemRowBlockEntity> {

    public static final EnumProperty<Direction.Axis> ROW = BlockStateProperties.HORIZONTAL_AXIS;

    public final ParallelTier tier;
    private final Supplier<? extends BlockEntityType<? extends ChemRowBlockEntity>> type;
    private final Supplier<? extends Block> lane;

    public ChemRowBlock(Properties properties, ParallelTier tier,
                        Supplier<? extends BlockEntityType<? extends ChemRowBlockEntity>> type, Supplier<? extends Block> lane) {
        super(properties, ChemRowBlockEntity.class, type::get);
        this.tier = tier;
        this.type = type;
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
                .setValue(ChemRowLaneBlock.ROW, row).setValue(ChemRowLaneBlock.POSITIVE, side > 0), 3);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            Direction.Axis row = state.getValue(ROW);
            for (int side : new int[] {-1, 1}) {
                BlockPos part = pos.relative(row, side);
                BlockState partState = level.getBlockState(part);
                if (partState.is(lane.get()) && ChemRowLaneBlock.masterPos(partState, part).equals(pos))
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

    @Override
    public BlockEntityType<? extends ChemRowBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
