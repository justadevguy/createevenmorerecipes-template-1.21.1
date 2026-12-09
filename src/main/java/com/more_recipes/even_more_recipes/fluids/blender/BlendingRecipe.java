package com.more_recipes.even_more_recipes.fluids.blender;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Blending ({@code createevenmorerecipes:blending}), the Inline Fluid Mixer: exactly two fluid ingredients, one fluid
 * result, no items. The amounts are only a RATIO (parts per result): the mixer blends continuously, a few mB per tick.
 */
public class BlendingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public BlendingRecipe(ProcessingRecipeParams params) {
        super(Blender.BLENDING, params);
    }

    public SizedFluidIngredient first() {
        return fluidIngredients.get(0);
    }

    public SizedFluidIngredient second() {
        return fluidIngredients.get(1);
    }

    /** The blended fluid for {@link #resultPerRun()} mB. */
    public FluidStack result() {
        return getFluidResults().get(0);
    }

    /** mB of result one "run" (the ratio's whole) makes. */
    public int resultPerRun() {
        return result().getAmount();
    }

    /** The smallest result amount whose ingredient amounts are whole mB. */
    public int step() {
        int g = gcd(resultPerRun(), gcd(first().amount(), second().amount()));
        return Math.max(1, resultPerRun() / Math.max(1, g));
    }

    private static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 2)
            errors.add("Blending needs exactly two fluid ingredients, not " + fluidIngredients.size() + ".");
        if (!ingredients.isEmpty())
            errors.add("Blending takes no item ingredients.");
        if (getFluidResults().size() != 1)
            errors.add("Blending needs exactly one fluid result.");
        if (!getRollableResults().isEmpty())
            errors.add("Blending makes no items.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }
}
