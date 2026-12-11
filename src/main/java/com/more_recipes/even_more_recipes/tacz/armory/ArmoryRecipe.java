package com.more_recipes.even_more_recipes.tacz.armory;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * One recipe class for the six Armory recipe types (Create's standard processing JSON in {@code recipe/<recipe name>/}):
 * item ingredients (a repeated entry is a count), at most one fluid ingredient on machines with a tank, 1 to 2 item
 * results, no fluid results, {@code processing_time} in ticks at 16 RPM. A tool (die or cutter) is never an ingredient.
 */
public class ArmoryRecipe extends StandardProcessingRecipe<SingleRecipeInput> {
    private final ArmoryKind kind;

    public ArmoryRecipe(ArmoryKind kind, ProcessingRecipeParams params) {
        super(Armory.recipeType(kind), params);
        this.kind = kind;
    }

    public ArmoryKind kind() {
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
        if (ingredients.isEmpty() && fluidIngredients.isEmpty())
            errors.add(kind.recipeName + " needs an ingredient.");
        if (kind == ArmoryKind.FILLING_STATION && fluidIngredients.isEmpty())
            errors.add("Ordnance filling needs one fluid ingredient.");
        if (kind.tankMb == 0 && !fluidIngredients.isEmpty())
            errors.add(kind.recipeName + " has no tank: no fluids.");
        if (!fluidResults.isEmpty())
            errors.add(kind.recipeName + " has no fluid results.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 128;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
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
    protected boolean canSpecifyDuration() {
        return true;
    }
}
