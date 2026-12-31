package com.more_recipes.even_more_recipes.workshop.machine;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import java.util.List;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe of every type made with {@link WorkshopRecipeType#create(String, RecipeLimits)}: only limits, no behaviour. Use it as
 * the machine's recipe ({@code WorkshopMachineBlockEntity<LimitedRecipe>}) and in JEI ({@code GridCategory.create(LimitedRecipe.class, ...)}).
 */
public class LimitedRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    private final RecipeLimits limits;

    public LimitedRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params, RecipeLimits limits) {
        super(type, params);
        this.limits = limits;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() && fluidIngredients.isEmpty())
            errors.add("A recipe needs at least one ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return limits.itemsIn();
    }

    @Override
    protected int getMaxOutputCount() {
        return limits.itemsOut();
    }

    @Override
    protected int getMaxFluidInputCount() {
        return limits.fluidsIn();
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return limits.fluidsOut();
    }

    @Override
    protected boolean canRequireHeat() {
        return limits.heat();
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
