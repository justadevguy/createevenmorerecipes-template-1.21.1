package com.more_recipes.even_more_recipes.fabrication.sand_caster;

import java.util.HashSet;
import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Sand casting ({@code createevenmorerecipes:sand_casting}) in the Sand Caster: exactly one fluid ingredient (molten
 * Cast Iron or Steel), up to 3 DIFFERENT item ingredients (a repeated entry is a count; one of them is the Casting Sand
 * the machine takes in its own slot), item results only. Create's standard processing JSON; {@code processing_time} is
 * optional (ticks at 16 RPM). Every recipe needs Heated (or hotter) under the machine, so there is no heat flag.
 * Written by {@code tools/fabrication/gen_fabrication_recipes.py}.
 */
public class SandCastingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SandCastingRecipe(ProcessingRecipeParams params) {
        super(SandCasters.SAND_CASTING, params);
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
            errors.add("Sand casting needs exactly one fluid ingredient.");
        if (!fluidResults.isEmpty())
            errors.add("Sand casting has no fluid results.");
        if (new HashSet<Ingredient>(ingredients).size() > SandCasterBlockEntity.INPUT_SLOTS)
            errors.add("Sand casting takes at most " + SandCasterBlockEntity.INPUT_SLOTS
                + " different item ingredients (the sand slot and two material slots).");
        if (getRollableResults().isEmpty())
            errors.add("Sand casting needs an item result.");
        return errors;
    }

    /** Entries, not types: a count is a repeated entry (up to two full stacks and the sand). */
    @Override
    protected int getMaxInputCount() {
        return 192;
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
