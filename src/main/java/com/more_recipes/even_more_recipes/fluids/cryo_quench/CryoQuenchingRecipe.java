package com.more_recipes.even_more_recipes.fluids.cryo_quench;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Cryo-quenching ({@code createevenmorerecipes:cryo_quenching}) in the Cryo-Quench Chamber: up to 2 item ingredients
 * and up to 1 cryo fluid ingredient (Liquid Nitrogen, Chilled Brine) in, up to 4 item results and 1 fluid result out.
 */
public class CryoQuenchingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public CryoQuenchingRecipe(ProcessingRecipeParams params) {
        super(CryoQuenches.CRYO_QUENCHING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() && fluidIngredients.isEmpty())
            errors.add("Cryo quenching needs at least one ingredient.");
        if (getRollableResults().isEmpty() && getFluidResults().isEmpty())
            errors.add("Cryo quenching needs at least one result.");
        return errors;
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
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
