package com.more_recipes.even_more_recipes.kinetic.transmission;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Overload Breaker: a clutch that trips by itself before its network overstresses. While {@code TRIPPED} it passes
 * no rotation, powers every side with a redstone signal of 15 and gives a comparator 15. It resets on its own after
 * ten seconds (a redstone signal into it does nothing).
 */
public class OverloadBreakerBlock extends TransmissionBlock {

    public static final BooleanProperty TRIPPED = BooleanProperty.create("tripped");

    public OverloadBreakerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TRIPPED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIPPED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return state.getValue(TRIPPED);
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(TRIPPED) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(TRIPPED) ? 15 : 0;
    }

    @Override
    public BlockEntityType<? extends TransmissionBlockEntity> getBlockEntityType() {
        return KineticTier.OVERLOAD_BREAKER_BE.get();
    }
}
