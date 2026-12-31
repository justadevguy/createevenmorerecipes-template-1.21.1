package com.more_recipes.even_more_recipes.culinary2.meat;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe classes of the six meat machines (Create's standard processing JSON; {@code processing_time} in ticks at 16 RPM, recipes in
 * {@code recipe/<type>/culinary2/}). A machine matches by its own inventories, so {@code matches} is false. Limits per type (items in /
 * items out / fluid in / fluid out): butchering 3 / 3 / 1 / 1 (the bone broth), stuffing 3 / 3, BBQ smoking 3 / 2, stir frying 3 / 2 / 1
 * (the cooking oil), simmering 3 / 1 / 1 (the stock, water or milk) and griddling 3 / 2. The last four need heat ({@code heat_requirement}).
 */
public final class MeatRecipes {

    private MeatRecipes() {}

    abstract static class Base extends StandardProcessingRecipe<SingleRecipeInput> {
        private final int inputs;
        private final int outputs;
        private final int fluidIn;
        private final int fluidOut;
        private final boolean heated;

        Base(WorkshopRecipeType type, ProcessingRecipeParams params, int inputs, int outputs, int fluidIn, int fluidOut, boolean heated) {
            super(type, params);
            this.inputs = inputs;
            this.outputs = outputs;
            this.fluidIn = fluidIn;
            this.fluidOut = fluidOut;
            this.heated = heated;
        }

        @Override
        public boolean matches(SingleRecipeInput input, Level level) {
            return false;
        }

        @Override
        protected boolean canRequireHeat() {
            return heated;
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
            return fluidIn;
        }

        @Override
        protected int getMaxFluidOutputCount() {
            return fluidOut;
        }
    }

    public static final class Butchering extends Base {
        public Butchering(ProcessingRecipeParams params) {
            super(Meat.BUTCHERING, params, 3, 3, 1, 1, false);
        }
    }

    public static final class Stuffing extends Base {
        public Stuffing(ProcessingRecipeParams params) {
            super(Meat.STUFFING, params, 3, 3, 0, 0, false);
        }
    }

    public static final class BbqSmoking extends Base {
        public BbqSmoking(ProcessingRecipeParams params) {
            super(Meat.BBQ_SMOKING, params, 3, 2, 0, 0, true);
        }
    }

    public static final class StirFrying extends Base {
        public StirFrying(ProcessingRecipeParams params) {
            super(Meat.STIR_FRYING, params, 3, 2, 1, 0, true);
        }
    }

    public static final class Simmering extends Base {
        public Simmering(ProcessingRecipeParams params) {
            super(Meat.SIMMERING, params, 3, 1, 1, 0, true);
        }
    }

    public static final class Griddling extends Base {
        public Griddling(ProcessingRecipeParams params) {
            super(Meat.GRIDDLING, params, 3, 2, 0, 0, true);
        }
    }
}
