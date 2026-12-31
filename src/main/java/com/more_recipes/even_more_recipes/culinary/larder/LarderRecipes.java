package com.more_recipes.even_more_recipes.culinary.larder;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe classes of the five larder machines of Culinary chat 3 (Create's standard processing JSON; {@code processing_time}
 * is in ticks at 16 RPM, {@code heat_requirement} only for the Confectionery Kettle and the Canning Line, one fluid ingredient
 * for the Ice Cream Churn and the Pickling Crock). A repeated ingredient entry is a count. Every machine matches by its own
 * inventories, so {@code matches} is false. Recipes live in {@code recipe/<type>/culinary/}.
 */
public final class LarderRecipes {

    private LarderRecipes() {}

    abstract static class Base extends StandardProcessingRecipe<SingleRecipeInput> {
        private final int inputs;
        private final int outputs;

        Base(WorkshopRecipeType type, ProcessingRecipeParams params, int inputs, int outputs) {
            super(type, params);
            this.inputs = inputs;
            this.outputs = outputs;
        }

        @Override
        public boolean matches(SingleRecipeInput input, Level level) {
            return false;
        }

        @Override
        public List<String> validate() {
            List<String> errors = super.validate();
            if (getMaxFluidInputCount() == 1 && fluidIngredients.size() != 1)
                errors.add("This recipe type needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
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
    }

    /** Confectionery Kettle: up to 3 ingredients, 3 results, heat. */
    public static final class Confectionery extends Base {
        public Confectionery(ProcessingRecipeParams params) {
            super(Larder.CONFECTIONERY, params, 3, 3);
        }

        @Override
        protected boolean canRequireHeat() {
            return true;
        }
    }

    /** Ice Cream Churn: up to 3 ingredients and exactly one fluid (Milk or Water), 3 results; the machine needs a Cold Plate. */
    public static final class IceCreamChurning extends Base {
        public IceCreamChurning(ProcessingRecipeParams params) {
            super(Larder.ICE_CREAM_CHURNING, params, 3, 3);
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }
    }

    /** Cheese Cave: up to 3 ingredients, 3 results, no heat; long recipes. */
    public static final class CheeseAging extends Base {
        public CheeseAging(ProcessingRecipeParams params) {
            super(Larder.CHEESE_AGING, params, 3, 3);
        }
    }

    /** Pickling Crock: up to 3 ingredients and exactly one fluid (Water), 3 results, no heat. */
    public static final class Pickling extends Base {
        public Pickling(ProcessingRecipeParams params) {
            super(Larder.PICKLING, params, 3, 3);
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }
    }

    /** Canning Line: up to 3 ingredients (an Empty Can and the food), 3 results, heat. */
    public static final class Canning extends Base {
        public Canning(ProcessingRecipeParams params) {
            super(Larder.CANNING, params, 3, 3);
        }

        @Override
        protected boolean canRequireHeat() {
            return true;
        }
    }
}
