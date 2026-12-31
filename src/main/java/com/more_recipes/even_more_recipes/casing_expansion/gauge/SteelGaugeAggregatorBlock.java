package com.more_recipes.even_more_recipes.casing_expansion.gauge;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Steel Gauge Aggregator: monitors up to 16 nearby Factory Gauges in range (using SableCompat for distances).
 * Emits comparator signal proportional to % satisfied, pulses redstone when any gauge is stalled/unsatisfied,
 * and pauses linked gauge monitoring while powered on its input face.
 */
public class SteelGaugeAggregatorBlock extends Block implements IBE<SteelGaugeAggregatorBlockEntity> {

    public static final BooleanProperty STALLED = BooleanProperty.create("stalled");
    public static final BooleanProperty PAUSED = BlockStateProperties.POWERED;

    public SteelGaugeAggregatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(STALLED, false).setValue(PAUSED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STALLED, PAUSED);
    }

    @Override
    public Class<SteelGaugeAggregatorBlockEntity> getBlockEntityClass() {
        return SteelGaugeAggregatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SteelGaugeAggregatorBlockEntity> getBlockEntityType() {
        return CasingExpansion.STEEL_GAUGE_AGGREGATOR_BE.get();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SteelGaugeAggregatorBlockEntity be ? be.comparatorOutput() : 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(STALLED) && !state.getValue(PAUSED) ? 15 : 0;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos fromPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, fromPos, movedByPiston);
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(PAUSED))
            level.setBlock(pos, state.setValue(PAUSED, powered), Block.UPDATE_ALL);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SteelGaugeAggregatorBlockEntity be)
            be.rescanNearby();
    }
}
