package com.more_recipes.even_more_recipes.fluids2.brewing;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

/**
 * The recipe class of the X5 chemistry types ({@code nitrating}, {@code propellant_mixing}, {@code soul_distilling},
 * {@code compounding}): a {@link BrewingRecipe} whose results may be a fluid, an item, or both (at least one), with up
 * to 3 input fluids; {@code heated} says whether {@code heat_requirement} is allowed.
 */
public class ChemRecipe extends BrewingRecipe {

    private final boolean heated;

    public ChemRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params, boolean heated) {
        super(type, params);
        this.heated = heated;
    }

    @Override
    protected boolean allowNoFluidResult() {
        return true;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 3;
    }

    @Override
    protected boolean canRequireHeat() {
        return heated;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (getFluidResults().isEmpty() && getRollableResults().isEmpty())
            errors.add("Needs a fluid or an item result.");
        return errors;
    }
}
