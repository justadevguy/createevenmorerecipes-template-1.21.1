package com.more_recipes.even_more_recipes.fluids.etcher;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Acid etching ({@code createevenmorerecipes:acid_etching}) in the Acid Etching Bath: 1-2 item ingredients and 1
 * acid fluid ingredient in, up to 2 item results out.
 */
public class AcidEtchingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_TIME = 60;

    public AcidEtchingRecipe(ProcessingRecipeParams params) {
        super(AcidEtchers.ACID_ETCHING, params);
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Acid etching needs at least one item ingredient.");
        if (fluidIngredients.size() != 1)
            errors.add("Acid etching needs exactly one fluid ingredient.");
        if (getRollableResults().isEmpty())
            errors.add("Acid etching needs at least one item result.");
        if (!getFluidResults().isEmpty())
            errors.add("Acid etching makes no fluid.");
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
        return 0;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
