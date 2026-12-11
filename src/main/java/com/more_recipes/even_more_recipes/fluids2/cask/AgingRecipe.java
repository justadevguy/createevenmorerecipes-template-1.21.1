package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Aging ({@code createevenmorerecipes:aging}, Wooden Casks): one or two fluids and up to four item ingredients (a repeated
 * entry is a count) in, one fluid out. Create's processing JSON: {@code processing_time} is the aging time in GAME TICKS
 * (24000 = one Minecraft day; casks do not use stress), the optional {@code woods} list names the casks that may run it
 * (empty = any). A cask ages as many whole batches of the recipe as its tanks and slots hold when it starts, all at once.
 */
public class AgingRecipe extends ProcessingRecipe<SingleRecipeInput, AgingParams> {

    public AgingRecipe(AgingParams params) {
        super(Casks.AGING, params);
    }

    /** Aging time of one run in game ticks. */
    public int ticks() {
        return Math.max(1, processingDuration);
    }

    public List<String> woods() {
        return params.woods;
    }

    /** True if a cask of this wood ({@code oak}, {@code spruce}, ...) may run the recipe. */
    public boolean allows(String wood) {
        return params.woods.isEmpty() || params.woods.contains(wood);
    }

    /** The fluid one run makes. */
    public FluidStack result() {
        return fluidResults.get(0);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.isEmpty())
            errors.add("Aging needs at least one fluid ingredient.");
        if (fluidResults.size() != 1)
            errors.add("Aging needs exactly one fluid result.");
        if (processingDuration <= 0)
            errors.add("Aging needs a processing_time in game ticks.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 12; // a repeated entry is a count (8 Dandelions + 2 Sugar)
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    /** Create's serializer with our params (the {@code woods} list rides along in the JSON and the packet). */
    public static class Serializer implements RecipeSerializer<AgingRecipe> {

        private final MapCodec<AgingRecipe> codec = ProcessingRecipe.codec(AgingRecipe::new, AgingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, AgingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(AgingRecipe::new, AgingParams.STREAM_CODEC);

        @Override
        public MapCodec<AgingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AgingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
