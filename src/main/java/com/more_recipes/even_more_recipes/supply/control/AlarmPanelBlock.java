package com.more_recipes.even_more_recipes.supply.control;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AlarmPanelBlock extends RulesBlock implements IBE<AlarmPanelBlockEntity> {

    public static final MapCodec<AlarmPanelBlock> CODEC = simpleCodec(AlarmPanelBlock::new);

    public AlarmPanelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof AlarmPanelBlockEntity be && be.alarms() > 0 ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof AlarmPanelBlockEntity be ? be.alarms() : 0;
    }

    @Override
    public Class<AlarmPanelBlockEntity> getBlockEntityClass() {
        return AlarmPanelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AlarmPanelBlockEntity> getBlockEntityType() {
        return ControlCentre.STOCK_ALARM_BE.get();
    }
}
