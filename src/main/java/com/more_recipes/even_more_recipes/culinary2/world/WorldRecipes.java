package com.more_recipes.even_more_recipes.culinary2.world;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe classes of the five world-cuisine machines (Create's standard processing JSON; {@code processing_time} in ticks at 16 RPM, recipes
 * in {@code recipe/<type>/culinary2/}). A machine matches by its own inventories, so {@code matches} is false. Limits per type (items in / items
 * out / fluid in): tortilla pressing 3 / 2, tandoor 3 / 2 (heated), sushi rolling 4 / 2, stacking 4 / 2 and steaming 3 / 2 / 1 (heated, the water).
 */
public final class WorldRecipes {

    private WorldRecipes() {}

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

    public static final class TortillaPressing extends Base {
        public TortillaPressing(ProcessingRecipeParams params) {
            super(World.TORTILLA_PRESSING, params, 3, 2, 0, 0, false);
        }
    }

    public static final class Tandoor extends Base {
        public Tandoor(ProcessingRecipeParams params) {
            super(World.TANDOOR, params, 3, 2, 0, 0, true);
        }
    }

    public static final class SushiRolling extends Base {
        public SushiRolling(ProcessingRecipeParams params) {
            super(World.SUSHI_ROLLING, params, 4, 2, 0, 0, false);
        }
    }

    public static final class Stacking extends Base {
        public Stacking(ProcessingRecipeParams params) {
            super(World.STACKING, params, 4, 2, 0, 0, false);
        }
    }

    public static final class Steaming extends Base {
        public Steaming(ProcessingRecipeParams params) {
            super(World.STEAMING, params, 3, 2, 1, 0, true);
        }
    }
}
