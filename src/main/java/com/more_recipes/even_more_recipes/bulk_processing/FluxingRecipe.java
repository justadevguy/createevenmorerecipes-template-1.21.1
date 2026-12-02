package com.more_recipes.even_more_recipes.bulk_processing;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** Bulk Fluxing: one item in, up to 12 (optionally chanced) items out. Same shape as Create's HauntingRecipe. */
public class FluxingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public FluxingRecipe(ProcessingRecipeParams params) {
        super(BulkRecipeTypes.FLUXING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !input.isEmpty() && ingredients.get(0).test(input.getItem(0));
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 12;
    }
}
