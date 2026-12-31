package com.more_recipes.even_more_recipes.workshop.loom;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Weaving ({@code createevenmorerecipes:weaving}) in the Mechanical Loom: up to 9 item ingredients (a repeated entry is
 * a count) and at most one fluid ingredient (Plant Oil) in, up to two item results out. Create's standard processing
 * JSON; {@code processing_time} is in ticks at 16 RPM.
 */
public class WeavingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public WeavingRecipe(ProcessingRecipeParams params) {
        super(Looms.WEAVING, params);
    }

    /** For the Mesh Loom's recipes, which share this shape. */
    protected WeavingRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params) {
        super(type, params);
    }

    /** The loom matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Weaving needs at least one item ingredient.");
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
    protected boolean canSpecifyDuration() {
        return true;
    }
}
