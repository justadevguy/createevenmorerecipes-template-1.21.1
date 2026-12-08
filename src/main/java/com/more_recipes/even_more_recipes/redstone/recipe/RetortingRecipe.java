package com.more_recipes.even_more_recipes.redstone.recipe;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Retorting ({@code createevenmorerecipes:retorting}), the Cinnabar Retort: 1 to 9 item ingredients (a repeated entry
 * is a count), 1 to 2 results of which at most 1 is a fluid, {@code processing_time} in ticks and the required
 * {@code "min_temperature"} (degrees C). The machine matches by its own slots, not through {@code matches}.
 */
public class RetortingRecipe extends ProcessingRecipe<SingleRecipeInput, RetortingParams> {

    public static final int DEFAULT_TIME = 200;
    public static final int MAX_INGREDIENTS = 9;

    public RetortingRecipe(RetortingParams params) {
        super(RedstoneSynthesis.RETORTING, params);
    }

    public int minTemperature() {
        return params.minTemperature;
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** The fluid one run gives (empty if none). */
    public FluidStack fluidResult() {
        return fluidResults.isEmpty() ? FluidStack.EMPTY : fluidResults.get(0);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Retorting needs at least one item ingredient.");
        if (!fluidIngredients.isEmpty())
            errors.add("Retorting takes no fluid ingredient.");
        int results = getRollableResults().size() + fluidResults.size();
        if (results < 1 || results > 2)
            errors.add("Retorting needs 1 to 2 results, not " + results + ".");
        if (params.minTemperature < 0 || params.minTemperature > 1700)
            errors.add("Retorting min_temperature " + params.minTemperature + " is not in 0 to 1700.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return MAX_INGREDIENTS;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    public static class Serializer implements RecipeSerializer<RetortingRecipe> {

        private final MapCodec<RetortingRecipe> codec = ProcessingRecipe.codec(RetortingRecipe::new, RetortingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, RetortingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(RetortingRecipe::new, RetortingParams.STREAM_CODEC);

        @Override
        public MapCodec<RetortingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RetortingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
