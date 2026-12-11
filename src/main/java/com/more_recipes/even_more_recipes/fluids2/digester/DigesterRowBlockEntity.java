package com.more_recipes.even_more_recipes.fluids2.digester;

import com.more_recipes.even_more_recipes.fluids2.brewing.ParallelKettleBlockEntity;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The master and lanes of the Parallel and Routed Sewage Digesters: the Parallel Kettle's machinery running {@code digesting}. */
public class DigesterRowBlockEntity extends ParallelKettleBlockEntity {

    public DigesterRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, tier);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Digesting.DIGESTING;
    }

    @Override
    protected int outputTankCount() {
        return 2;
    }

    @Override
    protected int defaultTime() {
        return DigesterBlockEntity.DEFAULT_TIME;
    }
}
