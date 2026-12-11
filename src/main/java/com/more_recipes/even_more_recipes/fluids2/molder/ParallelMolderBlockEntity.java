package com.more_recipes.even_more_recipes.fluids2.molder;

import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.ParallelKettleBlockEntity;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Block entity of the Parallel and Routed Injection Molders (master and lanes): the Molder's rules in a Kettle row. */
public class ParallelMolderBlockEntity extends ParallelKettleBlockEntity {

    public ParallelMolderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, tier);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Molding.MOLDING;
    }

    @Override
    protected boolean usesHeat() {
        return false;
    }

    @Override
    protected int defaultTime() {
        return MolderBlockEntity.DEFAULT_TIME;
    }

    @Override
    protected void consume(BrewingRecipe recipe) {
        MolderBlockEntity.consumeKeepingMoulds(this, recipe);
    }

    @Override
    protected boolean isReusable(ItemStack stack) {
        return Molding.isMould(stack);
    }
}
