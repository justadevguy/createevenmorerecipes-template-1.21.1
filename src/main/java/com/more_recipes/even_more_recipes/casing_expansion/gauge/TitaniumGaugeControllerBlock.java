package com.more_recipes.even_more_recipes.casing_expansion.gauge;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Titanium Predictive Gauge Controller: monitors nearby Factory Gauges on a slow tick (20 ticks), surfaces the
 * top 3 starved/bottleneck ingredients via Goggles and Display Links, and emits a comparator urgency signal.
 */
public class TitaniumGaugeControllerBlock extends Block implements IBE<TitaniumGaugeControllerBlockEntity> {

    public TitaniumGaugeControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<TitaniumGaugeControllerBlockEntity> getBlockEntityClass() {
        return TitaniumGaugeControllerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TitaniumGaugeControllerBlockEntity> getBlockEntityType() {
        return CasingExpansion.TITANIUM_GAUGE_CONTROLLER_BE.get();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TitaniumGaugeControllerBlockEntity be ? be.urgencySignal() : 0;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TitaniumGaugeControllerBlockEntity be)
            be.rescanNearby();
    }
}
