package com.more_recipes.even_more_recipes.fluidindustry.heat;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Sits on a heater and turns Thermal Oil hot. */
public class ThermalOilHeaterBlock extends LoopBlock implements IBE<ThermalOilHeaterBlockEntity> {

    private final boolean compressed;

    public ThermalOilHeaterBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(LAGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAGGED);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<ThermalOilHeaterBlockEntity> getBlockEntityClass() {
        return ThermalOilHeaterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ThermalOilHeaterBlockEntity> getBlockEntityType() {
        return (compressed ? HeatLoops.COMPRESSED_HEATER : HeatLoops.HEATER).type().get();
    }
}
