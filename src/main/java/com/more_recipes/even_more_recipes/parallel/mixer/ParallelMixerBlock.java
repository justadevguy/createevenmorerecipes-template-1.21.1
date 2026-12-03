package com.more_recipes.even_more_recipes.parallel.mixer;

import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlock;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Create's mixer over a row of three basins. Driven from above like Create's (its cog), so the row can run either
 * way: across the placer's view, so the three basins line up left to right.
 */
public class ParallelMixerBlock extends MechanicalMixerBlock implements ParallelRow {

    public static final EnumProperty<Direction.Axis> ROW_AXIS =
        EnumProperty.create("row_axis", Direction.Axis.class, Direction.Axis.X, Direction.Axis.Z);

    /** Stress per RPM compared to Create's mixer (three mixers' worth). */
    public static final double STRESS_MULTIPLIER = 3;

    /** True for the Compressed Parallel variant (its own block entity type; see the block entity). */
    public final boolean compressed;

    public ParallelMixerBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(ROW_AXIS, Direction.Axis.X));
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ROW_AXIS));
    }

    @Override
    public Direction.Axis rowAxis(BlockState state) {
        return state.getValue(ROW_AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null)
            return null;
        state = state.setValue(ROW_AXIS, context.getHorizontalDirection().getClockWise().getAxis());
        return ParallelRow.canPlaceParts(context.getLevel(), context.getClickedPos(), rowAxis(state)) ? state : null;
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

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    @Override
    public BlockEntityType<? extends MechanicalMixerBlockEntity> getBlockEntityType() {
        return compressed ? ParallelMachines.COMPRESSED_MIXER_BE.get() : ParallelMachines.MIXER_BE.get();
    }
}
