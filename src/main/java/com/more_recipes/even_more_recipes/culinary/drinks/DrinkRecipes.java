package com.more_recipes.even_more_recipes.culinary.drinks;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe classes of the six drink machines of Culinary chat 4 (Create's standard processing JSON; {@code processing_time} is in
 * ticks at 16 RPM). The Withering Rack and Coffee Roaster only handle items; the other four take up to 3 ingredients plus exactly one
 * fluid ingredient (the Espresso Machine's, Tea Press's and Shaker's water, milk or spirit; the Soda Fountain's Sparkling Water) and
 * pour exactly one fluid result into their output tank. {@code heat_requirement} only for the Tea Press, Coffee Roaster and Espresso
 * Machine. A repeated ingredient entry is a count. Every machine matches by its own inventories, so {@code matches} is false. Recipes
 * live in {@code recipe/<type>/culinary/}.
 */
public final class DrinkRecipes {

    private DrinkRecipes() {}

    abstract static class Base extends StandardProcessingRecipe<SingleRecipeInput> {
        private final int inputs;
        private final int outputs;
        private final boolean fluids;
        private final boolean heat;

        Base(WorkshopRecipeType type, ProcessingRecipeParams params, int inputs, int outputs, boolean fluids, boolean heat) {
            super(type, params);
            this.inputs = inputs;
            this.outputs = outputs;
            this.fluids = fluids;
            this.heat = heat;
        }

        @Override
        public boolean matches(SingleRecipeInput input, Level level) {
            return false;
        }

        @Override
        public List<String> validate() {
            List<String> errors = super.validate();
            if (fluids && getFluidIngredients().size() != 1)
                errors.add("This recipe type needs exactly one fluid ingredient, not " + getFluidIngredients().size() + ".");
            if (fluids && getFluidResults().size() != 1)
                errors.add("This recipe type needs exactly one fluid result, not " + getFluidResults().size() + ".");
            return errors;
        }

        @Override
        protected boolean canSpecifyDuration() {
            return true;
        }

        @Override
        protected boolean canRequireHeat() {
            return heat;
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
            return fluids ? 1 : 0;
        }

        @Override
        protected int getMaxFluidOutputCount() {
            return fluids ? 1 : 0;
        }
    }

    /** Tea Press: up to 3 ingredients, one fluid in (Water or Milk), one drink out, heat. */
    public static final class TeaPressing extends Base {
        public TeaPressing(ProcessingRecipeParams params) {
            super(Drinks.TEA_PRESSING, params, 3, 0, true, true);
        }
    }

    /** Withering Rack: up to 3 ingredients, 3 results, no heat. */
    public static final class Withering extends Base {
        public Withering(ProcessingRecipeParams params) {
            super(Drinks.WITHERING, params, 3, 3, false, false);
        }
    }

    /** Coffee Roaster: up to 3 ingredients, 3 results, heat. */
    public static final class Roasting extends Base {
        public Roasting(ProcessingRecipeParams params) {
            super(Drinks.ROASTING, params, 3, 3, false, true);
        }
    }

    /** Espresso Machine: up to 3 ingredients, one fluid in (Water or Milk), one drink out, heat. */
    public static final class Espresso extends Base {
        public Espresso(ProcessingRecipeParams params) {
            super(Drinks.ESPRESSO, params, 3, 0, true, true);
        }
    }

    /** Cocktail Shaker: up to 3 ingredients, one fluid in, one drink out, no heat. */
    public static final class Shaking extends Base {
        public Shaking(ProcessingRecipeParams params) {
            super(Drinks.SHAKING, params, 3, 0, true, false);
        }
    }

    /** Soda Fountain: up to 2 ingredients, one Sparkling Water in, one soda out; the machine needs a Cold Plate. */
    public static final class SodaDispensing extends Base {
        public SodaDispensing(ProcessingRecipeParams params) {
            super(Drinks.SODA_DISPENSING, params, 2, 0, true, false);
        }
    }
}
