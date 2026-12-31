package com.more_recipes.even_more_recipes.industry4;

import java.util.List;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * One recipe class for every Industry IV recipe type (Create's standard processing JSON in {@code recipe/<recipe name>/}):
 * item ingredients (a repeated entry is a count), at most one fluid ingredient on machines with a tank, 1 to 4 item
 * results, no fluid results, {@code processing_time} in ticks at 16 RPM, and a {@code heat_requirement} on heated kinds.
 */
public class Industry4Recipe extends StandardProcessingRecipe<SingleRecipeInput> {
    private final Industry4Kind kind;

    public Industry4Recipe(Industry4Kind kind, ProcessingRecipeParams params) {
        super(Industry4.recipeType(kind), params);
        this.kind = kind;
    }

    public Industry4Kind kind() {
        return kind;
    }

    /** The machines match by their own inventories. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add(kind.recipeName + " needs an item ingredient.");
        if (kind.tankMb == 0 && !fluidIngredients.isEmpty())
            errors.add(kind.recipeName + " has no tank: no fluids.");
        if (!fluidResults.isEmpty())
            errors.add(kind.recipeName + " has no fluid results.");
        if (!kind.heated && requiredHeat != HeatCondition.NONE)
            errors.add(kind.recipeName + " has no heater: no heat_requirement.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 64;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return kind.tankMb > 0 ? 1 : 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canRequireHeat() {
        return kind.heated;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
