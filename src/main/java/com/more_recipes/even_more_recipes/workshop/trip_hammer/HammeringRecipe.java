package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Forging on a Trip Anvil ({@code createevenmorerecipes:hammering}), Create's standard processing JSON.
 * <ul>
 * <li>Ingredients: 1 to 9 item entries, ALL taken from the one stack on the anvil (repeat an entry for a count:
 * three {@code c:plates/iron} entries need a stack of at least 3 sheets). No fluids.</li>
 * <li>Results: up to 4 items, chances allowed.</li>
 * <li>{@code processing_time} is the number of <b>strikes</b> (not ticks); missing or 0 means 1.</li>
 * </ul>
 * Rule for recipe authors: no hammering recipe may take another hammering recipe's result, or a stack would be
 * forged again on the same anvil before it moves on.
 */
public class HammeringRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public HammeringRecipe(ProcessingRecipeParams params) {
        super(TripHammers.HAMMERING, params);
    }

    /** How many items of the anvil stack one run takes. */
    public int inputCount() {
        return ingredients.size();
    }

    /** Strikes per run ({@code processing_time}, at least 1). */
    public int strikes() {
        return Math.max(1, getProcessingDuration());
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return matches(input.item());
    }

    /** Every ingredient accepts the stack and the stack holds enough for one run. */
    public boolean matches(ItemStack stack) {
        if (ingredients.isEmpty() || stack.getCount() < ingredients.size())
            return false;
        for (Ingredient ingredient : ingredients)
            if (!ingredient.test(stack))
                return false;
        return true;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Hammering needs at least one item ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
