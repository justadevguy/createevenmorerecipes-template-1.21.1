package com.more_recipes.even_more_recipes.fluids.reactor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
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

/**
 * Reacting ({@code createevenmorerecipes:reacting}) in the Chemical Reactor: up to 3 fluid and 2 item ingredients (a
 * repeated item entry is a count), up to 2 fluid and 2 item results, {@code heat_requirement}, {@code "ultra"} and an
 * optional {@code "catalyst"} (see {@link ReactingParams}). {@code processing_time} is in ticks at 64 RPM. The Reactor
 * matches by its own tanks and slots, not through the item-based {@code matches}.
 */
public class ReactingRecipe extends ProcessingRecipe<SingleRecipeInput, ReactingParams> {

    public static final int DEFAULT_TIME = 200;

    public ReactingRecipe(ReactingParams params) {
        super(Reactors.REACTING, params);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    public boolean ultra() {
        return params.ultra;
    }

    /** True if only the Titanium Chemical Reactor (Fluid Expansion III) runs this recipe. */
    public boolean titanium() {
        return params.titanium;
    }

    /** The catalyst ingredient, or null if the recipe needs none. */
    public @Nullable Ingredient catalyst() {
        return params.catalyst;
    }

    /** True if the stack is a catalyst this recipe takes. */
    public boolean usesCatalyst(ItemStack stack) {
        return params.catalyst != null && params.catalyst.test(stack);
    }

    /** The heat condition to show and test: Ultra implies superheated. */
    public HeatCondition heat() {
        return ultra() ? HeatCondition.SUPERHEATED : requiredHeat;
    }

    public boolean heatSatisfied(AutoclaveHeat heat) {
        return ultra() ? heat.ultra() : heat.satisfies(requiredHeat);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.isEmpty() && ingredients.isEmpty())
            errors.add("Reacting needs at least one ingredient.");
        if (fluidResults.isEmpty() && results.isEmpty())
            errors.add("Reacting needs at least one result.");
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
        return 3;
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

    /** Create's serializer with our params. */
    public static class Serializer implements RecipeSerializer<ReactingRecipe> {

        private final MapCodec<ReactingRecipe> codec = ProcessingRecipe.codec(ReactingRecipe::new, ReactingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, ReactingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(ReactingRecipe::new, ReactingParams.STREAM_CODEC);

        @Override
        public MapCodec<ReactingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ReactingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
