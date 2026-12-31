package com.more_recipes.even_more_recipes.gemworks;

import java.util.List;
import java.util.function.Function;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingParams;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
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
 * Base of the Gemworks lab recipes ({@code hpht_pressing}, {@code cvd_growing}): 1 to 2 item ingredients (a repeated
 * entry is a count), optionally one fluid, 1 to 2 (optionally chanced) item results. Create's standard processing JSON
 * with the {@code "ultra"} flag of {@link CrystalGrowingParams}; {@code processing_time} is in ticks at 16 RPM (the
 * Workshop scale) and {@code heat_requirement} is none, heated or superheated. Like the Autoclave, the machine matches
 * a recipe by its input slots and tank, not through the item-based {@code matches}. See {@code guide/systems/gemworks.md}.
 */
public abstract class GemRecipe extends ProcessingRecipe<SingleRecipeInput, CrystalGrowingParams> {

    public static final int DEFAULT_TIME = 400;

    protected GemRecipe(WorkshopRecipeType type, CrystalGrowingParams params) {
        super(type, params);
    }

    /** True if the recipe takes a fluid from the input tank (the CVD Reactor's feed gas). */
    protected abstract boolean needsFluid();

    /** False for a recipe that may give only fluids (the Acetylene Generator). */
    protected boolean needsItemResult() {
        return true;
    }

    /** True if the recipe needs Ultra heat. */
    public boolean ultra() {
        return params.ultra;
    }

    /** The heat condition to show and test: Ultra implies superheated. */
    public HeatCondition heat() {
        return ultra() ? HeatCondition.SUPERHEATED : requiredHeat;
    }

    /** True if the burner heat under the machine is enough to run the recipe. */
    public boolean heatSatisfied(AutoclaveHeat heat) {
        return ultra() ? heat.ultra() : heat.satisfies(requiredHeat);
    }

    /** The input fluid (only for a recipe that {@link #needsFluid()}). */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** True if the input slots and the tank hold everything one run needs. */
    public boolean matches(IItemHandler items, FluidStack fluid) {
        if (needsFluid() && (fluid.isEmpty() || !input().test(fluid)))
            return false;
        return ProcessingInputs.matches(ingredients, items);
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
        if (fluidIngredients.size() != (needsFluid() ? 1 : 0))
            errors.add("This recipe type needs " + (needsFluid() ? "exactly one" : "no") + " fluid ingredient, not "
                + fluidIngredients.size() + ".");
        if (ingredients.isEmpty())
            errors.add("Needs at least one item ingredient.");
        if (results.isEmpty() && needsItemResult())
            errors.add("Needs at least one item result.");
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
        return needsFluid() ? 1 : 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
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
    public static class Serializer<R extends GemRecipe> implements RecipeSerializer<R> {

        private final MapCodec<R> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, R> streamCodec;

        public Serializer(Function<CrystalGrowingParams, R> factory) {
            codec = ProcessingRecipe.codec(factory::apply, CrystalGrowingParams.CODEC);
            streamCodec = ProcessingRecipe.streamCodec(factory::apply, CrystalGrowingParams.STREAM_CODEC);
        }

        @Override
        public MapCodec<R> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, R> streamCodec() {
            return streamCodec;
        }
    }
}
