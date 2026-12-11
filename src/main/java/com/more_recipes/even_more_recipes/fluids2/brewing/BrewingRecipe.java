package com.more_recipes.even_more_recipes.fluids2.brewing;

import java.util.List;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Brewing ({@code createevenmorerecipes:brewing}, Brewing Kettle) and Carbonating ({@code createevenmorerecipes:carbonating},
 * Carbonator): up to 4 item ingredients (a repeated entry is a count) and up to 2 fluid ingredients in, one fluid and
 * optionally one item out. Create's standard processing JSON; {@code processing_time} is in ticks at 64 RPM. For the
 * Kettle {@code heat_requirement} says what burner is needed (the recipes of this mod say {@code heated}); a recipe
 * without a heat requirement runs without a burner at half speed. The Carbonator has no heat. The machines match by
 * their own tanks and slots, not through the item-based {@code matches}.
 */
public class BrewingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public BrewingRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params) {
        super(type, params);
    }

    /** Length in ticks at 64 RPM (the machine's default if the recipe gives none). */
    public int time(int defaultTime) {
        return processingDuration > 0 ? processingDuration : defaultTime;
    }

    public HeatCondition heat() {
        return requiredHeat;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.isEmpty() && ingredients.isEmpty())
            errors.add("Needs at least one ingredient.");
        if (needsFluidResult() && (fluidResults.size() > getMaxFluidOutputCount() || (fluidResults.isEmpty() && !allowNoFluidResult())))
            errors.add(allowNoFluidResult() ? "Needs at most " + getMaxFluidOutputCount() + " fluid result(s)." : "Needs exactly one fluid result.");
        if (!needsFluidResult() && (!fluidResults.isEmpty() || results.isEmpty()))
            errors.add("Needs an item result and no fluid result.");
        return errors;
    }

    /** True (brewing, carbonating, X5 chemistry): the result is a fluid. False (X2 Molding / Layup): the result is an item. */
    protected boolean needsFluidResult() {
        return true;
    }

    /** Brewing and Carbonating always make a fluid; the X5 chemistry types may make an item only. */
    protected boolean allowNoFluidResult() {
        return false;
    }

    @Override
    protected int getMaxInputCount() {
        return 4;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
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
