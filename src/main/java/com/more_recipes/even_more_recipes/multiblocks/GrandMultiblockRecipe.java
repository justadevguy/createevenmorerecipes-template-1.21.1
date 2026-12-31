package com.more_recipes.even_more_recipes.multiblocks;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.content.processing.recipe.HeatCondition;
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
 * Recipe type {@code createevenmorerecipes:grand_multiblock}: up to 9 item inputs, 2 fluid inputs,
 * 4 item outputs, 2 fluid outputs, heat requirement, processing duration, and target {@link MultiblockDef}.
 */
public class GrandMultiblockRecipe extends ProcessingRecipe<SingleRecipeInput, GrandMultiblockParams> {

    public static final int DEFAULT_TIME = 160;

    public GrandMultiblockRecipe(GrandMultiblockParams params) {
        super(GrandMultiblocks.RECIPE_TYPE, params);
    }

    public String machine() {
        return params.machine;
    }

    public int minHatchTier() {
        return params.minHatchTier;
    }

    public HeatCondition heat() {
        return requiredHeat;
    }

    public boolean heatSatisfied(AutoclaveHeat heat) {
        return heat.satisfies(requiredHeat);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    public boolean hasFluidInput() {
        return !fluidIngredients.isEmpty();
    }

    public List<SizedFluidIngredient> fluidInputs() {
        return fluidIngredients;
    }

    public boolean matchesFluids(FluidStack fluidA, FluidStack fluidB) {
        if (fluidIngredients.isEmpty())
            return true;
        if (fluidIngredients.size() == 1) {
            SizedFluidIngredient ing = fluidIngredients.get(0);
            return (!fluidA.isEmpty() && ing.test(fluidA)) || (!fluidB.isEmpty() && ing.test(fluidB));
        }
        SizedFluidIngredient i0 = fluidIngredients.get(0);
        SizedFluidIngredient i1 = fluidIngredients.get(1);
        return (!fluidA.isEmpty() && i0.test(fluidA) && !fluidB.isEmpty() && i1.test(fluidB))
            || (!fluidA.isEmpty() && i1.test(fluidA) && !fluidB.isEmpty() && i0.test(fluidB));
    }

    public boolean matches(IItemHandler items, FluidStack fluidA, FluidStack fluidB) {
        return matchesFluids(fluidA, fluidB) && ProcessingInputs.matches(ingredients, items);
    }

    public boolean usesItem(ItemStack stack) {
        for (Ingredient ing : ingredients)
            if (ing.test(stack))
                return true;
        return false;
    }

    public void consumeItems(IItemHandler items) {
        ProcessingInputs.consume(ingredients, items);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (MultiblockDef.byId(params.machine) == null)
            errors.add("Grand multiblock recipe names unknown machine '" + params.machine + "'.");
        if (ingredients.isEmpty() && fluidIngredients.isEmpty())
            errors.add("Grand multiblock recipe needs at least one item or fluid ingredient.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 4;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    public static class Serializer implements RecipeSerializer<GrandMultiblockRecipe> {
        private static final MapCodec<GrandMultiblockRecipe> CODEC =
            GrandMultiblockParams.CODEC.xmap(GrandMultiblockRecipe::new, r -> r.params);
        private static final StreamCodec<RegistryFriendlyByteBuf, GrandMultiblockRecipe> STREAM_CODEC =
            GrandMultiblockParams.STREAM_CODEC.map(GrandMultiblockRecipe::new, r -> r.params);

        @Override
        public MapCodec<GrandMultiblockRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GrandMultiblockRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
