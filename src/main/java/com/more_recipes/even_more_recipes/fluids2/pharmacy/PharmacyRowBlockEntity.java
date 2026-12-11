package com.more_recipes.even_more_recipes.fluids2.pharmacy;

import com.more_recipes.even_more_recipes.fluids2.brewing.ParallelKettleBlockEntity;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The master and lanes of the Parallel and Routed Pharmacy Reactors: the Parallel Kettle's machinery running {@code compounding} without a burner. */
public class PharmacyRowBlockEntity extends ParallelKettleBlockEntity {

    public PharmacyRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, tier);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Pharmacy.COMPOUNDING;
    }

    @Override
    protected boolean usesHeat() {
        return false;
    }

    @Override
    protected int defaultTime() {
        return PharmacyReactorBlockEntity.DEFAULT_TIME;
    }
}
