package com.more_recipes.even_more_recipes.redstone.recipe;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Charge infusing ({@code createevenmorerecipes:charge_infusing}), the Charge Infuser: exactly one item in, exactly
 * one item out, {@code processing_time} in ticks (at 128 RPM) and {@code "min_speed"} (RPM, default 128).
 */
public class ChargeInfusingRecipe extends ProcessingRecipe<SingleRecipeInput, ChargeInfusingParams> {

    public static final int DEFAULT_TIME = 200;

    public ChargeInfusingRecipe(ChargeInfusingParams params) {
        super(RedstoneSynthesis.CHARGE_INFUSING, params);
    }

    public int minSpeed() {
        return params.minSpeed;
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    public Ingredient ingredient() {
        return ingredients.get(0);
    }

    public ItemStack result() {
        return getRollableResults().get(0).getStack();
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Charge infusing needs exactly one item ingredient.");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Charge infusing takes and gives no fluid.");
        if (getRollableResults().size() != 1)
            errors.add("Charge infusing needs exactly one item result.");
        if (params.minSpeed < 1 || params.minSpeed > 256)
            errors.add("Charge infusing min_speed " + params.minSpeed + " is not in 1 to 256.");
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

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    public static class Serializer implements RecipeSerializer<ChargeInfusingRecipe> {

        private final MapCodec<ChargeInfusingRecipe> codec =
            ProcessingRecipe.codec(ChargeInfusingRecipe::new, ChargeInfusingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, ChargeInfusingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(ChargeInfusingRecipe::new, ChargeInfusingParams.STREAM_CODEC);

        @Override
        public MapCodec<ChargeInfusingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChargeInfusingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
