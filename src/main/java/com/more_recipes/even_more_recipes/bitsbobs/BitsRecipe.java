package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * A Bits & Bobs machine recipe (Washer Punch {@code punching}, Cold Header {@code cold_heading}, Thread Roller
 * {@code thread_rolling}, Wire Former {@code wire_forming}): item ingredients in (a repeated entry is a count), item
 * results out, no fluids. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM. The recipes
 * are written by {@code tools/smallparts/gen_smallparts.py}; the four types share this class.
 */
public class BitsRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public BitsRecipe(WorkshopRecipeType type, ProcessingRecipeParams params) {
        super(type, params);
    }

    /** The machines match by their own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("A Bits & Bobs recipe needs at least one item ingredient.");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Bits & Bobs machines have no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 16;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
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
