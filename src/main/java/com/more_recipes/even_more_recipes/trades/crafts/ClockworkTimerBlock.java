package com.more_recipes.even_more_recipes.trades.crafts;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * The Clockwork Timer (chat 6, Brass Watchmaker's Bench): a kinetic redstone clock. A shaft through the block (the facing axis)
 * drives it; it pulses a redstone signal every {@code 1280 / RPM} ticks (at least 4) and a comparator reads how far the next pulse is.
 */
public class ClockworkTimerBlock extends HorizontalKineticBlock implements IBE<ClockworkTimerBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public ClockworkTimerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ClockworkTimerBlockEntity be ? be.progress() : 0;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<ClockworkTimerBlockEntity> getBlockEntityClass() {
        return ClockworkTimerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ClockworkTimerBlockEntity> getBlockEntityType() {
        return Handicrafts.CLOCKWORK_TIMER_BE.get();
    }
}
