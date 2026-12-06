package com.more_recipes.even_more_recipes.fabrication.caster;

import java.util.HashSet;
import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Die casting ({@code createevenmorerecipes:die_casting}) in the Die Caster: exactly one fluid ingredient (molten
 * metal), up to 2 DIFFERENT item ingredients (a repeated entry is a count; the machine has 2 input slots), item results
 * only. Create's standard processing JSON. {@code processing_time} is optional (ticks at 64 RPM). Every recipe needs an
 * Ultra-heated Extreme Blaze Burner under the machine, so there is no heat flag. Written by
 * {@code tools/fabrication/gen_fabrication_recipes.py}.
 */
public class CastingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public CastingRecipe(ProcessingRecipeParams params) {
        super(DieCasters.DIE_CASTING, params);
    }

    /** The caster matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Die casting needs exactly one fluid ingredient.");
        if (!fluidResults.isEmpty())
            errors.add("Die casting has no fluid results.");
        if (new HashSet<Ingredient>(ingredients).size() > 2)
            errors.add("Die casting takes at most 2 different item ingredients (the caster has 2 input slots).");
        if (getRollableResults().isEmpty())
            errors.add("Die casting needs an item result.");
        return errors;
    }

    /** Entries, not types: a count is a repeated entry (up to two full stacks). */
    @Override
    protected int getMaxInputCount() {
        return 128;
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
