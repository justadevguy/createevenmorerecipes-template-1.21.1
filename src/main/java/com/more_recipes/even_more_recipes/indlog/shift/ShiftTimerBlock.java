package com.more_recipes.even_more_recipes.indlog.shift;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Shift Timer: redstone on every side while its shift is on (see {@link ShiftTimerBlockEntity}). */
public class ShiftTimerBlock extends HorizontalDirectionalBlock implements IBE<ShiftTimerBlockEntity>, IWrenchable {

    public static final MapCodec<ShiftTimerBlock> CODEC = simpleCodec(ShiftTimerBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public ShiftTimerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, POWERED));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
    public Class<ShiftTimerBlockEntity> getBlockEntityClass() {
        return ShiftTimerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ShiftTimerBlockEntity> getBlockEntityType() {
        return IndLog.SHIFT_TIMER_BE.get();
    }
}
