package com.more_recipes.even_more_recipes.frontier.crucible;

import java.util.List;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Alloying ({@code createevenmorerecipes:crucible_alloying}) in the Alloy Crucible: up to 4 item ingredients, up to 1 optional
 * fluid ingredient, up to 4 item results, and a heat requirement (default HEATED).
 */
public class CrucibleAlloyingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public CrucibleAlloyingRecipe(ProcessingRecipeParams params) {
        super(AlloyCrucibles.ALLOYING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() || ingredients.size() > 4)
            errors.add("Alloying needs 1 to 4 item ingredients.");
        if (fluidIngredients.size() > 1)
            errors.add("Alloying supports at most 1 fluid ingredient.");
        if (!fluidResults.isEmpty())
            errors.add("Alloying has no fluid results.");
        if (getRollableResults().isEmpty() || getRollableResults().size() > 4)
            errors.add("Alloying needs 1 to 4 item results.");
        return errors;
    }

    public List<Ingredient> itemIngredients() {
        return ingredients;
    }

    public List<SizedFluidIngredient> fluidIngredients() {
        return fluidIngredients;
    }

    public List<ItemStack> itemResults() {
        return getRollableResults().stream().map(r -> r.getStack()).toList();
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : AlloyCrucibleBlockEntity.DEFAULT_TIME;
    }

    public HeatCondition requiredHeat() {
        return getRequiredHeat() == HeatCondition.NONE ? HeatCondition.HEATED : getRequiredHeat();
    }

    @Override
    protected int getMaxInputCount() {
        return 4;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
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

    @Override
    protected boolean canRequireHeat() {
        return true;
    }
}
