package com.more_recipes.even_more_recipes.fluids.drilling;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Well Logger: set beside a Wellhead, it reads out the state of the well and its reservoir. */
public class WellLoggerBlock extends Block implements IBE<WellLoggerBlockEntity> {

    public WellLoggerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(WellLoggerBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<WellLoggerBlockEntity> getBlockEntityClass() {
        return WellLoggerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WellLoggerBlockEntity> getBlockEntityType() {
        return DrillingWorks.LOGGER.type().get();
    }
}
