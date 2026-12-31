package com.more_recipes.even_more_recipes.culinary2.industrial;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe class of the Dishwasher (Create's standard processing JSON; {@code processing_time} in ticks at 16 RPM, recipes in
 * {@code recipe/dishwashing/culinary2/}). A machine matches by its own inventories, so {@code matches} is false. Limits: 2 items in, 2 out,
 * one fluid in (the water), no heat.
 */
public final class IndustrialRecipes {

    private IndustrialRecipes() {}

    public static final class Dishwashing extends StandardProcessingRecipe<SingleRecipeInput> {

        public Dishwashing(ProcessingRecipeParams params) {
            super(Industrial.DISHWASHING, params);
        }

        @Override
        public boolean matches(SingleRecipeInput input, Level level) {
            return false;
        }

        @Override
        protected boolean canSpecifyDuration() {
            return true;
        }

        @Override
        protected int getMaxInputCount() {
            return 2;
        }

        @Override
        protected int getMaxOutputCount() {
            return 2;
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }
    }
}
