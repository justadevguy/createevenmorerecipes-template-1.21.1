package com.more_recipes.even_more_recipes.frontier.tanning;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Debarking ({@code createevenmorerecipes:debarking}) in the Debarker: exactly one item ingredient (a log or wood), up to
 * three item results (the stripped log and its Bark). Create's standard processing JSON; {@code processing_time} is in
 * ticks at 16 RPM.
 */
public class DebarkingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public DebarkingRecipe(ProcessingRecipeParams params) {
        super(Tanning.DEBARKING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Debarking needs exactly one item ingredient, not " + ingredients.size() + ".");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
