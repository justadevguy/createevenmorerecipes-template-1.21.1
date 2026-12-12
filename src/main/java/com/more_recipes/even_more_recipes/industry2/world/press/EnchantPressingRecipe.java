package com.more_recipes.even_more_recipes.industry2.world.press;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** The Enchantment Press's descriptive recipe ({@code enchantment_pressing}): two Enchanted Books and 3 Lapis make one a level higher; the block entity does the matching. */
public class EnchantPressingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public EnchantPressingRecipe(ProcessingRecipeParams params) {
        super(EnchantmentPresses.PRESSING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 5)
            errors.add("Enchantment pressing lists exactly five ingredients: two Enchanted Books and three Lapis Lazuli.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 5;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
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
