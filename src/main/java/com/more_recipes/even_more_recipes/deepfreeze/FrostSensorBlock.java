package com.more_recipes.even_more_recipes.deepfreeze;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The Frost Sensor: gives redstone by the best cold level on any of its 6 sides (a Cold Plate, Cold Manifold, Ice Chest or
 * Cryogenic Trap next to it): none 0, chilled 3, frozen 7, cryogenic 11, absolute 15. Its own {@link #SENSED} property is
 * not the shared {@code cold} one, so it is never mistaken for a cold source. Event driven (a neighbour change schedules
 * one read), no ticker. The comparator output is the same number.
 */
public class FrostSensorBlock extends Block {
    public static final MapCodec<FrostSensorBlock> CODEC = simpleCodec(FrostSensorBlock::new);
    public static final EnumProperty<ColdLevel> SENSED = EnumProperty.create("sensed", ColdLevel.class);
    /** Redstone power by level ordinal (NONE, CHILLED, FROZEN, CRYOGENIC, ABSOLUTE). */
    public static final int[] SIGNAL = {0, 3, 7, 11, 15};

    public FrostSensorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SENSED, ColdLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(SENSED));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        schedule(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        schedule(level, pos);
    }

    private void schedule(Level level, BlockPos pos) {
        if (!level.isClientSide && !level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 2);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ColdLevel now = ColdLevel.around(level, pos);
        if (state.getValue(SENSED) != now)
            level.setBlock(pos, state.setValue(SENSED, now), 3);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return SIGNAL[state.getValue(SENSED).ordinal()];
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return SIGNAL[state.getValue(SENSED).ordinal()];
    }
}
