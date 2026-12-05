package com.more_recipes.even_more_recipes.workshop.sifter;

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
 * Sifting ({@code createevenmorerecipes:sifting}): one item ingredient (the material, 1 per run) shaken through a
 * mesh into up to 20 (chanced) item results. Create's standard processing JSON plus a required {@code "mesh"}
 * ingredient that the mesh slot must satisfy (it isn't consumed: each run wears it by 1). {@code processing_time} is in
 * ticks at 16 RPM. The Sifter matches by its two input slots, see {@link SifterBlockEntity}.
 */
public class SiftingRecipe extends ProcessingRecipe<SingleRecipeInput, SiftingParams> {

    public SiftingRecipe(SiftingParams params) {
        super(Sifters.SIFTING, params);
    }

    /** What the mesh slot must hold. */
    public Ingredient mesh() {
        return params.mesh;
    }

    /** The material this recipe sifts. */
    public Ingredient material() {
        return ingredients.get(0);
    }

    public boolean usesMaterial(ItemStack stack) {
        return !ingredients.isEmpty() && ingredients.get(0).test(stack);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return usesMaterial(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 1)
            errors.add("Sifting needs exactly one item ingredient, not " + ingredients.size() + ".");
        if (!fluidIngredients.isEmpty() || !fluidResults.isEmpty())
            errors.add("Sifting has no fluids.");
        if (params.mesh.isEmpty())
            errors.add("Sifting needs a mesh.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 20;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    /** Create's serializer with our params (the mesh rides along in the JSON and the packet). */
    public static class Serializer implements RecipeSerializer<SiftingRecipe> {

        private final MapCodec<SiftingRecipe> codec = ProcessingRecipe.codec(SiftingRecipe::new, SiftingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, SiftingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(SiftingRecipe::new, SiftingParams.STREAM_CODEC);

        @Override
        public MapCodec<SiftingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SiftingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
