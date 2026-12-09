package com.more_recipes.even_more_recipes.fluids.bottler;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Placeholder recipe of the Bottling Machine. The machine does not read data pack recipes: it fills with Create's own
 * Spout logic ({@code FillingBySpout}), so every Create {@code filling} recipe, bucket, bottle and fluid container
 * works. The Workshop base needs a recipe object, so {@link BottlerBlockEntity} offers one built in code.
 */
public class BottlingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public BottlingRecipe(ProcessingRecipeParams params) {
        super(Bottlers.BOTTLING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }
}
