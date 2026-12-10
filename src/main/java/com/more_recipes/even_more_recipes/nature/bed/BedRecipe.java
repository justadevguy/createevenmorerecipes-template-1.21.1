package com.more_recipes.even_more_recipes.nature.bed;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * A growing-bed recipe (Mushroom Cellar {@code cellar_growing}, Kelp Tank {@code tank_growing}): up to three item
 * ingredients (a repeated entry is a count; the first is the seed stock) and, for the tank, one fluid ingredient (water),
 * making up to three item results. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 * The result must contain more of the seed stock than the recipe takes (growing, not sorting).
 */
public class BedRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public BedRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params) {
        super(type, params);
    }

    /** The beds match by their own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("A growing-bed recipe needs at least one item ingredient.");
        if (results.isEmpty())
            errors.add("A growing-bed recipe needs at least one item result.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 3;
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
