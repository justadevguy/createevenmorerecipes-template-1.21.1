package com.more_recipes.even_more_recipes.frontier2.textile;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Rope walking ({@code createevenmorerecipes:rope_walking}) in the Rope Walk: up to 9 item entries (a repeated entry is a count) and one optional fluid ingredient (Pine Pitch) in, up to two item results out. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class RopeWalkRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public RopeWalkRecipe(ProcessingRecipeParams params) {
        super(Textile.ROPE_WALKING, params);
    }

    /** The machine matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Rope walking needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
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
