package com.more_recipes.even_more_recipes.industry3.frame;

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
 * Framework processing ({@code createevenmorerecipes:frame_processing}): 0 to 9 item ingredients (a repeated entry is
 * a count), at most one fluid ingredient, up to 4 item and 2 fluid results, {@code processing_time} in ticks and a
 * {@code heat_requirement}, run by the multiblock named in {@code "machine"} once its structure has
 * {@code "min_weight"} throughput weight and {@code "special"} SPECIAL segments.
 */
public class FrameRecipe extends ProcessingRecipe<SingleRecipeInput, FrameParams> {

    public static final int DEFAULT_TIME = 200;

    public FrameRecipe(FrameParams params) {
        super(Frames.PROCESSING, params);
    }

    public String machine() {
        return params.machine;
    }

    public int minWeight() {
        return params.minWeight;
    }

    public int special() {
        return params.special;
    }

    public boolean hasFluidInput() {
        return !fluidIngredients.isEmpty();
    }

    public SizedFluidIngredient fluidInput() {
        return fluidIngredients.get(0);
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

    /** True if a structure of this weight and special count can run the recipe. */
    public boolean structureSatisfied(int weight, int specials) {
        return weight >= params.minWeight && specials >= params.special;
    }

    public boolean matchesFluid(FluidStack stack) {
        return !hasFluidInput() || (!stack.isEmpty() && fluidInput().test(stack));
    }

    public boolean matches(IItemHandler items, FluidStack fluid) {
        return matchesFluid(fluid) && ProcessingInputs.matches(ingredients, items);
    }

    public boolean usesItem(ItemStack stack) {
        for (Ingredient ingredient : ingredients)
            if (ingredient.test(stack))
                return true;
        return false;
    }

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
        if (FrameMachine.byId(params.machine) == null)
            errors.add("Frame processing names an unknown machine '" + params.machine + "'.");
        if (ingredients.isEmpty() && fluidIngredients.isEmpty())
            errors.add("Frame processing needs an item or a fluid ingredient.");
        if (params.minWeight < 1 || params.special < 0)
            errors.add("Frame processing min_weight must be at least 1 and special at least 0.");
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
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 2;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    public static class Serializer implements RecipeSerializer<FrameRecipe> {

        private final MapCodec<FrameRecipe> codec = ProcessingRecipe.codec(FrameRecipe::new, FrameParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, FrameRecipe> streamCodec =
            ProcessingRecipe.streamCodec(FrameRecipe::new, FrameParams.STREAM_CODEC);

        @Override
        public MapCodec<FrameRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FrameRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
