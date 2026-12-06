package com.more_recipes.even_more_recipes.workshop.sifter;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Sifting ({@code createevenmorerecipes:sifting}): one item ingredient (the material, 1 per run) shaken through a
 * mesh into up to 24 (chanced) item results, results and tag results together. Create's standard processing JSON plus a
 * required {@code "mesh"} ingredient that the mesh slot must satisfy (it isn't consumed: each run wears it by 1), an
 * optional {@code "tag_results"} list ({@link SiftingParams.TagResult}) and at most one fluid ingredient (a "wet"
 * recipe: the Sifter drains it every run, and prefers a wet recipe over a dry one while it has the fluid).
 * {@code processing_time} is in ticks at 16 RPM. The Sifter matches by its two input slots and tank, see
 * {@link SifterBlockEntity}.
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

    /** The tag results (empty for most recipes). */
    public List<SiftingParams.TagResult> tagResults() {
        return params.tagResults;
    }

    /** True if the recipe has a fluid ingredient (it is a wet recipe). */
    public boolean isWet() {
        return !fluidIngredients.isEmpty();
    }

    /** Namespaces a tag result prefers, in order; any other namespace comes after, by item id. */
    private static final List<String> NAMESPACE_ORDER =
        List.of("createevenmorerecipes", "create", "minecraft", "thermal", "mekanism", "immersiveengineering");

    private static int namespaceRank(ResourceLocation id) {
        int rank = NAMESPACE_ORDER.indexOf(id.getNamespace());
        return rank < 0 ? NAMESPACE_ORDER.size() : rank;
    }

    private static final Comparator<Item> TAG_ORDER =
        Comparator.<Item>comparingInt(item -> namespaceRank(BuiltInRegistries.ITEM.getKey(item)))
            .thenComparing(item -> BuiltInRegistries.ITEM.getKey(item).toString());

    /** Every item of a tag, best first: preferred namespaces in order, then the others by item id. */
    public static List<Item> tagItems(TagKey<Item> tag) {
        return BuiltInRegistries.ITEM.getTag(tag)
            .map(set -> set.stream().map(Holder::value).sorted(TAG_ORDER).toList())
            .orElse(List.of());
    }

    /** The one item a tag result gives: the first of {@link #tagItems}, none if the tag is empty or unknown. */
    public static Optional<Item> resolveTag(TagKey<Item> tag) {
        return BuiltInRegistries.ITEM.getTag(tag).flatMap(set -> set.stream().map(Holder::value).min(TAG_ORDER));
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
        if (!fluidResults.isEmpty())
            errors.add("Sifting has no fluid results.");
        if (results.size() + params.tagResults.size() > getMaxOutputCount())
            errors.add("Sifting has more item results (" + results.size() + ") plus tag results ("
                + params.tagResults.size() + ") than supported (" + getMaxOutputCount() + ").");
        if (params.mesh.isEmpty())
            errors.add("Sifting needs a mesh.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 24;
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
