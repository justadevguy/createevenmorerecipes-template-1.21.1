package com.more_recipes.even_more_recipes.pyro.engines;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;

/**
 * The Cogeneration Unit: an engine that also heats. It carries Create's {@code BlazeBurnerBlock.HEAT_LEVEL} property (only NONE and
 * KINDLED are ever set, like the Coke Firebox), so a Basin on top reads Heated from it and a boiler counts it as a Kindled burner.
 */
public class CogenerationBlock extends EngineBlock {

    public CogenerationBlock(Properties properties) {
        this(properties, false);
    }

    public CogenerationBlock(Properties properties, boolean compressed) {
        super(properties, EngineKind.COGENERATION, compressed);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(BlazeBurnerBlock.HEAT_LEVEL);
        super.createBlockStateDefinition(builder);
    }
}
