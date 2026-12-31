package com.more_recipes.even_more_recipes.fluidindustry.heat;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Goes under a machine and heats it from hot oil. It only counts as hot while the machine above wants heat. */
public class HeatJacketBlock extends LoopBlock implements IBE<HeatJacketBlockEntity> {

    public HeatJacketBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LAGGED, false)
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAGGED, BlazeBurnerBlock.HEAT_LEVEL);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<HeatJacketBlockEntity> getBlockEntityClass() {
        return HeatJacketBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeatJacketBlockEntity> getBlockEntityType() {
        return HeatLoops.HEAT_JACKET.type().get();
    }
}
