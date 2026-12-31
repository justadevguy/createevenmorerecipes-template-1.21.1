package com.more_recipes.even_more_recipes.pyro.upgrades;

import com.more_recipes.even_more_recipes.pyro.engines.EngineBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;

/**
 * Sits on a running fuel engine and gives its waste heat (Kindled) to a Basin or boiler above. A Stirling Engine burns nothing, so
 * it gives none (no heat loop). Engines change their state when they start and stop, which updates this block.
 */
public class ExhaustRecuperatorBlock extends Block {

    public ExhaustRecuperatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(BlazeBurnerBlock.HEAT_LEVEL);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        update(state, level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        update(state, level, pos);
    }

    private static void update(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide)
            return;
        BlockState below = level.getBlockState(pos.below());
        boolean hot = below.getBlock() instanceof EngineBlock engine && engine.kind().burnsFuel() && below.getValue(EngineBlock.LIT);
        HeatLevel heat = hot ? HeatLevel.KINDLED : HeatLevel.NONE;
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != heat)
            level.setBlock(pos, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), Block.UPDATE_ALL);
    }
}
