package com.more_recipes.even_more_recipes.millworks.instruments;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The Tower Clock: a Cast Iron wall clock, 4 pixels thick. POWERED is the 10-tick pulse at its two shift hours. */
public class TowerClockBlock extends WallDialBlock<TowerClockBlockEntity> {

    public static final MapCodec<TowerClockBlock> CODEC = simpleCodec(TowerClockBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public TowerClockBlock(Properties properties) {
        super(properties, 4);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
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
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(TowerClockBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<TowerClockBlockEntity> getBlockEntityClass() {
        return TowerClockBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TowerClockBlockEntity> getBlockEntityType() {
        return MillInstruments.TOWER_CLOCK_BE.get();
    }
}
