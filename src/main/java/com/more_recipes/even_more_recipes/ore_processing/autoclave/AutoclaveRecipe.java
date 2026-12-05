package com.more_recipes.even_more_recipes.ore_processing.autoclave;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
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
 * Autoclaving: 1 to 9 item ingredients (a repeated entry is a count) and exactly one fluid in, up to 4 (optionally
 * chanced) items and 2 fluids out. Create's standard processing JSON; {@code processing_time} is in ticks at 64 RPM
 * and {@code heat_requirement} is none, heated or superheated as usual. The extra optional {@code "ultra": true}
 * asks for an Ultra-heated Extreme Blaze Burner (and implies superheated). The Autoclave matches a recipe by its
 * input slots and tank (see {@link #matches(IItemHandler, FluidStack)}), not through the item-based {@code matches}.
 */
public class AutoclaveRecipe extends ProcessingRecipe<SingleRecipeInput, AutoclaveParams> {

    public static final int DEFAULT_TIME = 200;

    public AutoclaveRecipe(AutoclaveParams params) {
        super(BulkRecipeTypes.AUTOCLAVING, params);
    }

    /** True if the recipe needs Ultra heat. */
    public boolean ultra() {
        return params.ultra;
    }

    /** The heat condition to show and test: Ultra implies superheated. */
    public HeatCondition heat() {
        return ultra() ? HeatCondition.SUPERHEATED : requiredHeat;
    }

    /** True if the burner heat under the Autoclave is enough to run the recipe. */
    public boolean heatSatisfied(AutoclaveHeat heat) {
        return ultra() ? heat.ultra() : heat.satisfies(requiredHeat);
    }

    /** The Autoclave's input fluid; the recipe has exactly one. */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** True if the tank content is this recipe's fluid. */
    public boolean matches(FluidStack stack) {
        return !stack.isEmpty() && input().test(stack);
    }

    /** True if the input slots and the tank hold everything one run needs. */
    public boolean matches(IItemHandler items, FluidStack fluid) {
        return matches(fluid) && ProcessingInputs.matches(ingredients, items);
    }

    /** True if this recipe has an ingredient that takes the stack (of any amount). */
    public boolean usesItem(ItemStack stack) {
        for (Ingredient ingredient : ingredients)
            if (ingredient.test(stack))
                return true;
        return false;
    }

    /** Takes one run's items out of the slots (call after {@link #matches(IItemHandler, FluidStack)}). */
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
            errors.add("Autoclaving needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (ingredients.isEmpty())
            errors.add("Autoclaving needs at least one item ingredient.");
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

    /** Create's serializer with our params (the {@code ultra} flag rides along in the JSON and the packet). */
    public static class Serializer implements RecipeSerializer<AutoclaveRecipe> {

        private final MapCodec<AutoclaveRecipe> codec = ProcessingRecipe.codec(AutoclaveRecipe::new, AutoclaveParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, AutoclaveRecipe> streamCodec =
            ProcessingRecipe.streamCodec(AutoclaveRecipe::new, AutoclaveParams.STREAM_CODEC);

        @Override
        public MapCodec<AutoclaveRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AutoclaveRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
