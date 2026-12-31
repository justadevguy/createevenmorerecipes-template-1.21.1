package com.more_recipes.even_more_recipes.logistics2.sensor;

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
 * Stock Sensor: tuned to a logistics network like a Factory Gauge (click a Stock Link with the item). It reads the
 * stock of one item (or filter) and gives redstone for it: analog on every side and to comparators. The bulb on its
 * front glows while the signal is above 0.
 */
public class StockSensorBlock extends HorizontalDirectionalBlock implements IBE<StockSensorBlockEntity>, IWrenchable {

    public static final MapCodec<StockSensorBlock> CODEC = simpleCodec(StockSensorBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public StockSensorBlock(Properties properties) {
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
        return level.getBlockEntity(pos) instanceof StockSensorBlockEntity sensor ? sensor.signal() : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StockSensorBlockEntity sensor ? sensor.signal() : 0;
    }

    @Override
    public Class<StockSensorBlockEntity> getBlockEntityClass() {
        return StockSensorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StockSensorBlockEntity> getBlockEntityType() {
        return Logistics2.STOCK_SENSOR_BE.get();
    }
}
