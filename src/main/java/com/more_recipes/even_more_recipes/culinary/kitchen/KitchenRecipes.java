package com.more_recipes.even_more_recipes.culinary.kitchen;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe classes of the five kitchen machines (Create's standard processing JSON; {@code processing_time} is in ticks
 * at 16 RPM, {@code heat_requirement} only for the Brick Oven and the Deep Fryer). A repeated ingredient entry is a count.
 * Every machine matches by its own inventories, so {@code matches} is false. Recipes live in {@code recipe/<type>/culinary/}.
 */
public final class KitchenRecipes {

    private KitchenRecipes() {}

    abstract static class Base extends StandardProcessingRecipe<SingleRecipeInput> {
        Base(WorkshopRecipeType type, ProcessingRecipeParams params) {
            super(type, params);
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
    }

    /** Proofing Cabinet: up to 2 ingredients, 1 result (dough rising), no heat. */
    public static final class Proofing extends Base {
        public Proofing(ProcessingRecipeParams params) {
            super(Kitchen.PROOFING, params);
        }

        @Override
        protected int getMaxInputCount() {
            return 2;
        }

        @Override
        protected int getMaxOutputCount() {
            return 1;
        }
    }

    /** Brick Oven: up to 3 ingredients, 2 results, heat. */
    public static final class Baking extends Base {
        public Baking(ProcessingRecipeParams params) {
            super(Kitchen.BAKING, params);
        }

        @Override
        protected int getMaxInputCount() {
            return 3;
        }

        @Override
        protected int getMaxOutputCount() {
            return 2;
        }

        @Override
        protected boolean canRequireHeat() {
            return true;
        }
    }

    /** Deep Fryer: up to 3 ingredients and exactly one fluid (Plant Oil), 2 results, heat. */
    public static final class Frying extends Base {
        public Frying(ProcessingRecipeParams params) {
            super(Kitchen.FRYING, params);
        }

        @Override
        protected int getMaxInputCount() {
            return 3;
        }

        @Override
        protected int getMaxOutputCount() {
            return 2;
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

    /** Noodle Press: up to 3 ingredient entries, 2 results, no heat. */
    public static final class NoodlePressing extends Base {
        public NoodlePressing(ProcessingRecipeParams params) {
            super(Kitchen.NOODLE_PRESSING, params);
        }

        @Override
        protected int getMaxInputCount() {
            return 3;
        }

        @Override
        protected int getMaxOutputCount() {
            return 2;
        }
    }

    /** Plating Station: a Dinner Plate and up to 4 more ingredients, exactly 1 result (the meal), no heat. */
    public static final class Plating extends Base {
        public Plating(ProcessingRecipeParams params) {
            super(Kitchen.PLATING, params);
        }

        @Override
        protected int getMaxInputCount() {
            return 5;
        }

        @Override
        protected int getMaxOutputCount() {
            return 1;
        }
    }
}
