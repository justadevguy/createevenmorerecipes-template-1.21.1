package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe classes of the Bakery update (Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM).
 * The machine matches by its own inventories, so {@code matches} is false. Recipes live in {@code recipe/<type>/culinary/}.
 */
public final class BakeryRecipes {

    private BakeryRecipes() {}

    /**
     * Decorating Station: up to 4 item ingredients (a repeated entry is a count) and exactly one fluid ingredient (a frosting,
     * 250 mB), one item result (a cake or a topping), no heat.
     */
    public static final class CakeDecorating extends StandardProcessingRecipe<SingleRecipeInput> {
        public CakeDecorating(ProcessingRecipeParams params) {
            super(Bakery.CAKE_DECORATING, params);
        }

        @Override
        public boolean matches(SingleRecipeInput input, Level level) {
            return false;
        }

        @Override
        public List<String> validate() {
            List<String> errors = super.validate();
            if (fluidIngredients.size() != 1)
                errors.add("This recipe type needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
            return errors;
        }

        @Override
        protected boolean canSpecifyDuration() {
            return true;
        }

        @Override
        protected int getMaxInputCount() {
            return 4;
        }

        @Override
        protected int getMaxOutputCount() {
            return 1;
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }
    }

    /** Common base of the Pastry machines: item ingredients (a repeat is a count), no heat, one item result. */
    abstract static class PastryBase extends StandardProcessingRecipe<SingleRecipeInput> {
        PastryBase(com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType type, ProcessingRecipeParams params) {
            super(type, params);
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
        protected int getMaxOutputCount() {
            return 1;
        }
    }

    /** Pastry Sheeter: up to 3 item ingredients (Dough or Sweet Dough and Butter), one result, no fluid. */
    public static final class Laminating extends PastryBase {
        public Laminating(ProcessingRecipeParams params) {
            super(BakeryPastry.LAMINATING, params);
        }

        @Override
        protected int getMaxInputCount() {
            return 3;
        }
    }

    /** Glazing Rack: up to 2 item ingredients and exactly one fluid (a frosting, 50 mB), one result. */
    public static final class Glazing extends PastryBase {
        public Glazing(ProcessingRecipeParams params) {
            super(BakeryPastry.GLAZING, params);
        }

        @Override
        public List<String> validate() {
            List<String> errors = super.validate();
            if (fluidIngredients.size() != 1)
                errors.add("This recipe type needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
            return errors;
        }

        @Override
        protected int getMaxInputCount() {
            return 2;
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }
    }

    /** Sourdough Crock: up to 3 item ingredients and at most one fluid (Water or Plant Oil), one result. */
    public static final class Sourdough extends PastryBase {
        public Sourdough(ProcessingRecipeParams params) {
            super(BakeryPastry.SOURDOUGH, params);
        }

        @Override
        protected int getMaxInputCount() {
            return 3;
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }
    }

    /** Common base of the Chocolatier machines: up to 4 item entries (a repeat is a count) and exactly one fluid (a frosting), one result. */
    abstract static class FrostedBase extends PastryBase {
        FrostedBase(com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType type, ProcessingRecipeParams params) {
            super(type, params);
        }

        @Override
        public List<String> validate() {
            List<String> errors = super.validate();
            if (fluidIngredients.size() != 1)
                errors.add("This recipe type needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
            return errors;
        }

        @Override
        protected int getMaxInputCount() {
            return 4;
        }

        @Override
        protected int getMaxFluidInputCount() {
            return 1;
        }
    }

    /** Cooling Rack: cookies, bars or sponge and a frosting set into iced or coated treats. */
    public static final class Cooling extends FrostedBase {
        public Cooling(ProcessingRecipeParams params) {
            super(BakeryChocolatier.COOLING, params);
        }
    }

    /** Chocolate Fountain: fruit, pretzels or marshmallows dipped in Ganache or Caramel Sauce. */
    public static final class Dipping extends FrostedBase {
        public Dipping(ProcessingRecipeParams params) {
            super(BakeryChocolatier.DIPPING, params);
        }
    }
}
