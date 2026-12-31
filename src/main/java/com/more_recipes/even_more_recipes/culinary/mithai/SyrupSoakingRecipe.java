package com.more_recipes.even_more_recipes.culinary.mithai;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The Syrup Vat's recipes (Create's standard processing JSON; {@code heat_requirement: heated}, one syrup fluid). The machine
 * matches by its own inventories, so {@code matches} is false. Recipes live in {@code recipe/syrup_soaking/culinary/}.
 */
public class SyrupSoakingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public SyrupSoakingRecipe(ProcessingRecipeParams params) {
        super(Mithai.SYRUP_SOAKING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("A syrup soaking recipe needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        return errors;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    protected int getMaxInputCount() {
        return 3;
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }
}
