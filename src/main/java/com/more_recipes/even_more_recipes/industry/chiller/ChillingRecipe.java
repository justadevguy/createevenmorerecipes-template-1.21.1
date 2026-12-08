package com.more_recipes.even_more_recipes.industry.chiller;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Chilling ({@code createevenmorerecipes:chilling}) in the Cryo Chiller: up to 2 item ingredients (a repeated entry is
 * a count) and at most one fluid ingredient in, up to 9 item results and one fluid result out. Create's standard
 * processing JSON; {@code processing_time} is in ticks at 16 RPM. The optional {@code "cold"} ({@code chilled},
 * {@code frozen}, {@code cryogenic}) needs a Cold Plate of that level beside the chiller.
 */
public class ChillingRecipe extends ProcessingRecipe<SingleRecipeInput, ChillingParams> {

    public ChillingRecipe(ChillingParams params) {
        super(Chillers.CHILLING, params);
    }

    /** The cold the recipe needs from a Cold Plate beside the chiller, or NONE. */
    public ColdLevel cold() {
        return params.cold;
    }

    /** The chiller matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() && fluidIngredients.isEmpty())
            errors.add("Chilling needs at least one ingredient.");
        if (fluidResults.size() > 1)
            errors.add("Chilling makes at most one fluid.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 2;
    }

    @Override
    protected int getMaxOutputCount() {
        return 9;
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

    /** Create's serializer with our params (the {@code cold} field rides along in the JSON and the packet). */
    public static class Serializer implements RecipeSerializer<ChillingRecipe> {

        private final MapCodec<ChillingRecipe> codec = ProcessingRecipe.codec(ChillingRecipe::new, ChillingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, ChillingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(ChillingRecipe::new, ChillingParams.STREAM_CODEC);

        @Override
        public MapCodec<ChillingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChillingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
