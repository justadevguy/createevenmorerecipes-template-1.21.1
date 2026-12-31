package com.more_recipes.even_more_recipes.fluidindustry.heat;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A reservoir of cold Thermal Oil that feeds the block below it. */
public class ExpansionTankBlock extends Block implements IBE<ExpansionTankBlockEntity>, IWrenchable {

    public ExpansionTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(ExpansionTankBlockEntity::signal).orElse(0);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<ExpansionTankBlockEntity> getBlockEntityClass() {
        return ExpansionTankBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ExpansionTankBlockEntity> getBlockEntityType() {
        return HeatLoops.EXPANSION_TANK.type().get();
    }
}
