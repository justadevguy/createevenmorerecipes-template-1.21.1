package com.more_recipes.even_more_recipes.quartz.growth;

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
 * Crystal growing: 1 to 2 item ingredients (a repeated entry is a count) and exactly one fluid in, 1 to 2 (optionally
 * chanced) items out. Create's standard processing JSON; {@code processing_time} is in ticks at 16 RPM (the Workshop scale) and
 * {@code heat_requirement} is none, heated or superheated as usual. The optional {@code "ultra": true} asks for an
 * Ultra-heated Extreme Blaze Burner (and implies superheated); non-ultra recipes run in any Growth Chamber. Like the
 * Autoclave, the machine matches a recipe by its input slots and tank, not through the item-based {@code matches}.
 */
public class CrystalGrowingRecipe extends ProcessingRecipe<SingleRecipeInput, CrystalGrowingParams> {

    public static final int DEFAULT_TIME = 200;

    public CrystalGrowingRecipe(CrystalGrowingParams params) {
        super(CrystalGrowing.TYPE, params);
    }

    /** True if the recipe needs Ultra heat. */
    public boolean ultra() {
        return params.ultra;
    }

    /** The heat condition to show and test: Ultra implies superheated. */
    public HeatCondition heat() {
        return ultra() ? HeatCondition.SUPERHEATED : requiredHeat;
    }

    /** True if the burner heat under the chamber is enough to run the recipe. */
    public boolean heatSatisfied(AutoclaveHeat heat) {
        return ultra() ? heat.ultra() : heat.satisfies(requiredHeat);
    }

    /** The input fluid; the recipe has exactly one. */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** True if the tank content is this recipe's fluid (in any amount). */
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
            errors.add("Crystal growing needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (ingredients.isEmpty())
            errors.add("Crystal growing needs at least one item ingredient.");
        if (results.isEmpty())
            errors.add("Crystal growing needs at least one item result.");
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
    public static class Serializer implements RecipeSerializer<CrystalGrowingRecipe> {

        private final MapCodec<CrystalGrowingRecipe> codec =
            ProcessingRecipe.codec(CrystalGrowingRecipe::new, CrystalGrowingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, CrystalGrowingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(CrystalGrowingRecipe::new, CrystalGrowingParams.STREAM_CODEC);

        @Override
        public MapCodec<CrystalGrowingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CrystalGrowingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
