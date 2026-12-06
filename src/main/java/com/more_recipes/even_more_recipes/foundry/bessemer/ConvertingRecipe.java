package com.more_recipes.even_more_recipes.foundry.bessemer;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Converting ({@code createevenmorerecipes:converting}): the Bessemer Converter's recipes. Create's standard processing
 * JSON with exactly one fluid ingredient, 0 to 2 item ingredients (a repeated entry is a count), exactly one fluid
 * result, up to 2 item results, {@code processing_time} in ticks (progress is 1 per tick of full blast), plus the
 * optional {@code min_temperature} (default {@value #DEFAULT_MIN_TEMPERATURE}) and {@code min_air} (default
 * {@value #DEFAULT_MIN_AIR}). The converter matches by its tank and flux slot, not through the item-based
 * {@code matches}.
 */
public class ConvertingRecipe extends ProcessingRecipe<SingleRecipeInput, ConvertingParams> {

    public static final int DEFAULT_TIME = 600;
    public static final int DEFAULT_MIN_TEMPERATURE = 1500;
    public static final float DEFAULT_MIN_AIR = 4.0f;

    public ConvertingRecipe(ConvertingParams params) {
        super(BessemerConverters.CONVERTING, params);
    }

    /** The input fluid; the recipe has exactly one. */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    /** The output fluid; the recipe has exactly one. */
    public FluidStack fluidResult() {
        return fluidResults.get(0);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    public int minTemperature() {
        return params.minTemperature;
    }

    public float minAir() {
        return params.minAir;
    }

    /** True if the tank holds a run's worth of the input fluid and the slot(s) hold the item ingredients. */
    public boolean matches(FluidStack fluid, IItemHandler items) {
        return !fluid.isEmpty() && input().test(fluid) && ProcessingInputs.matches(ingredients, items);
    }

    /** True if the fluid (of any amount) is this recipe's input. */
    public boolean takesFluid(FluidStack stack) {
        return !stack.isEmpty() && input().ingredient().test(stack);
    }

    /** True if some ingredient takes this item. */
    public boolean usesItem(ItemStack stack) {
        for (Ingredient ingredient : ingredients)
            if (ingredient.test(stack))
                return true;
        return false;
    }

    /** Takes one run's items out of the slots (call after {@link #matches(FluidStack, IItemHandler)}). */
    public void consume(IItemHandler items) {
        ProcessingInputs.consume(ingredients, items);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Converting needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (fluidResults.size() != 1)
            errors.add("Converting needs exactly one fluid result, not " + fluidResults.size() + ".");
        if (params.minAir < 0)
            errors.add("Converting min_air must not be negative.");
        return errors;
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

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    /** Create's serializer with our params. */
    public static class Serializer implements RecipeSerializer<ConvertingRecipe> {

        private final MapCodec<ConvertingRecipe> codec = ProcessingRecipe.codec(ConvertingRecipe::new, ConvertingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, ConvertingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(ConvertingRecipe::new, ConvertingParams.STREAM_CODEC);

        @Override
        public MapCodec<ConvertingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ConvertingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
