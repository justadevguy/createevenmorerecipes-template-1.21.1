package com.more_recipes.even_more_recipes.frontier.storm;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Charging ({@code createevenmorerecipes:charging}) in the Storm Collector: ONE item ingredient (1 per run), ONE item
 * result and a required {@code "charge"} cost ({@link ChargingParams}). No fluids, no heat, no duration (the collector
 * does one run per 10 ticks).
 */
public class ChargingRecipe extends ProcessingRecipe<SingleRecipeInput, ChargingParams> {

    public ChargingRecipe(ChargingParams params) {
        super(StormCollectors.CHARGING, params);
    }

    public Ingredient ingredient() {
        return ingredients.get(0);
    }

    public ItemStack result() {
        return getRollableResults().get(0).getStack();
    }

    /** Charge one run costs. */
    public int charge() {
        return params.charge;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !input.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Charging needs exactly one item ingredient, not " + ingredients.size() + ".");
        if (results.size() != 1)
            errors.add("Charging needs exactly one item result, not " + results.size() + ".");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Charging has no fluids.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
    }

    /** Create's serializer with our params (the charge rides along in the JSON and the packet). */
    public static class Serializer implements RecipeSerializer<ChargingRecipe> {

        private final MapCodec<ChargingRecipe> codec = ProcessingRecipe.codec(ChargingRecipe::new, ChargingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, ChargingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(ChargingRecipe::new, ChargingParams.STREAM_CODEC);

        @Override
        public MapCodec<ChargingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChargingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
