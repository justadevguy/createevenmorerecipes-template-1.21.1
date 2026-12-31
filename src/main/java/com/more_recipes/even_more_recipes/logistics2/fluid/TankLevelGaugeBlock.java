package com.more_recipes.even_more_recipes.logistics2.fluid;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Tank Level Gauge: placed against a tank (its back reads the block behind it). Redstone on every side and to
 * comparators, a Display Source, and with an Order Slip in its slot it sends that order while the tank is low.
 * {@code POWERED} lights the low lamp (below the threshold).
 */
public class TankLevelGaugeBlock extends HorizontalDirectionalBlock implements IBE<TankLevelGaugeBlockEntity>, IWrenchable {

    public static final MapCodec<TankLevelGaugeBlock> CODEC = simpleCodec(TankLevelGaugeBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public TankLevelGaugeBlock(Properties properties) {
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

    /** Clicking a tank's side puts the back against it; otherwise it faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof TankLevelGaugeBlockEntity gauge ? gauge.signal() : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TankLevelGaugeBlockEntity gauge ? gauge.signal() : 0;
    }

    @Override
    public Class<TankLevelGaugeBlockEntity> getBlockEntityClass() {
        return TankLevelGaugeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TankLevelGaugeBlockEntity> getBlockEntityType() {
        return Logistics2.TANK_LEVEL_GAUGE_BE.get();
    }
}
