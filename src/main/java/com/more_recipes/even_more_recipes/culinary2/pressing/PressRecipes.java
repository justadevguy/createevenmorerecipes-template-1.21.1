package com.more_recipes.even_more_recipes.culinary2.pressing;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe classes of the Cold Press and the Culturing Crock (Create's standard processing JSON; {@code processing_time} in ticks at
 * 16 RPM, recipes in {@code recipe/<type>/culinary2/}). A machine matches by its own inventories, so {@code matches} is false.
 * Cold pressing: up to 3 item ingredients and at most one fluid ingredient, exactly one fluid result and at most one item result.
 * Culturing: up to 3 item ingredients and at most one fluid ingredient, up to 3 item results, no fluid result.
 */
public final class PressRecipes {

    private PressRecipes() {}

    abstract static class Base extends StandardProcessingRecipe<SingleRecipeInput> {
        private final int inputs;
        private final int outputs;
        private final boolean fluidResult;

        Base(WorkshopRecipeType type, ProcessingRecipeParams params, int inputs, int outputs, boolean fluidResult) {
            super(type, params);
            this.inputs = inputs;
            this.outputs = outputs;
            this.fluidResult = fluidResult;
        }

        @Override
        public boolean matches(SingleRecipeInput input, Level level) {
            return false;
        }

        @Override
        public List<String> validate() {
            List<String> errors = super.validate();
            if (fluidResult && getFluidResults().size() != 1)
                errors.add("A cold pressing recipe needs exactly one fluid result, not " + getFluidResults().size() + ".");
            return errors;
        }

        @Override
        protected boolean canSpecifyDuration() {
            return true;
        }

        @Override
        protected int getMaxInputCount() {
            return inputs;
        }

        @Override
        protected int getMaxOutputCount() {
            return outputs;
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }

        @Override
        protected int getMaxFluidOutputCount() {
            return fluidResult ? 1 : 0;
        }
    }

    public static final class ColdPressing extends Base {
        public ColdPressing(ProcessingRecipeParams params) {
            super(Pressing.COLD_PRESSING, params, 3, 1, true);
        }
    }

    public static final class Culturing extends Base {
        public Culturing(ProcessingRecipeParams params) {
            super(Pressing.CULTURING, params, 3, 3, false);
        }
    }
}
