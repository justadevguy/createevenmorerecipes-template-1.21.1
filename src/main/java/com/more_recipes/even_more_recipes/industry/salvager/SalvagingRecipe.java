package com.more_recipes.even_more_recipes.industry.salvager;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Salvaging ({@code createevenmorerecipes:salvaging}) in the Salvager: one item ingredient (an item of equipment) and
 * up to 9 item results. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM. The results
 * are what a full-durability item returns: the machine scales every count by the item's remaining durability.
 */
public class SalvagingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SalvagingRecipe(ProcessingRecipeParams params) {
        super(Salvagers.SALVAGING, params);
    }

    /** The salvager matches by its own inventory, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Salvaging needs exactly one item ingredient.");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Salvaging has no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 9;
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
