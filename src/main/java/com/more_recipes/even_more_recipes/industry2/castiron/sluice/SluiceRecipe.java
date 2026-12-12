package com.more_recipes.even_more_recipes.industry2.castiron.sluice;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Sluicing ({@code createevenmorerecipes:washing}), Create's standard processing JSON: one item ingredient and one
 * fluid ingredient (water), up to 2 (optionally chanced) item results, {@code processing_time} in ticks.
 */
public class SluiceRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 60;

    public SluiceRecipe(ProcessingRecipeParams params) {
        super(Sluices.SLUICING, params);
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    public boolean usesItem(ItemStack stack) {
        return !ingredients.isEmpty() && ingredients.get(0).test(stack);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Sluicing needs exactly one item ingredient.");
        if (fluidIngredients.size() != 1)
            errors.add("Sluicing needs exactly one fluid ingredient.");
        if (!fluidResults.isEmpty())
            errors.add("Sluicing makes items only.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
