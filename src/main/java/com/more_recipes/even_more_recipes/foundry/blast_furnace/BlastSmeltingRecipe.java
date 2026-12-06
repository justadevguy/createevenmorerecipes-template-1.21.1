package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Blast smelting ({@code createevenmorerecipes:blast_smelting}): Create's processing JSON for a Blast Furnace. 1 to
 * {@value #MAX_KINDS} different item ingredients (a repeated entry is a count: three {@code c:ingots/iron} entries
 * are 3 ingots, so one entry may be repeated up to a stack), up to 4 item results with chances, at most 1 fluid
 * result, {@code processing_time} in ticks at the furnace's normal speed, and the required
 * {@code "min_temperature"} (degrees C): the furnace makes no progress below it.
 * <p>
 * The furnace matches it against its input slots itself ({@link #maxRuns}), not through the item-based
 * {@code matches}.
 */
public class BlastSmeltingRecipe extends ProcessingRecipe<SingleRecipeInput, BlastSmeltingParams> {

    public static final int DEFAULT_TIME = 200;
    /** The furnace has this many input slots, so a recipe has at most this many different ingredients. */
    public static final int MAX_KINDS = 3;
    public static final int MAX_ITEMS = 16;

    /** One ingredient and how many of it a single run takes. */
    public record Requirement(Ingredient ingredient, int count) {}

    private List<Requirement> requirements;

    public BlastSmeltingRecipe(BlastSmeltingParams params) {
        super(BlastFurnaces.BLAST_SMELTING, params);
    }

    public int minTemperature() {
        return params.minTemperature;
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** The fluid one run gives (empty if none). */
    public FluidStack fluidResult() {
        return fluidResults.isEmpty() ? FluidStack.EMPTY : fluidResults.get(0);
    }

    /** The ingredients with repeated entries folded into counts, in recipe order. */
    public List<Requirement> requirements() {
        if (requirements == null) {
            List<Requirement> found = new ArrayList<>();
            for (Ingredient ingredient : ingredients) {
                int index = -1;
                for (int i = 0; i < found.size(); i++)
                    if (found.get(i).ingredient().equals(ingredient))
                        index = i;
                if (index < 0)
                    found.add(new Requirement(ingredient, 1));
                else
                    found.set(index, new Requirement(ingredient, found.get(index).count() + 1));
            }
            requirements = List.copyOf(found);
        }
        return requirements;
    }

    /**
     * How many runs (0 to {@code cap}) the given input stacks hold the ingredients for. Does not change the stacks.
     * An ingredient takes from any slot that matches it.
     */
    public int maxRuns(List<ItemStack> slots, int cap) {
        for (int runs = cap; runs >= 1; runs--) {
            List<ItemStack> copy = new ArrayList<>(slots.size());
            for (ItemStack stack : slots)
                copy.add(stack.copy());
            if (take(copy, runs))
                return runs;
        }
        return 0;
    }

    /** Takes {@code runs} runs' worth of ingredients out of the stacks (changing them); false if they don't hold enough (stacks are then partly taken from: use a copy to test). */
    public boolean take(List<ItemStack> slots, int runs) {
        for (Requirement requirement : requirements()) {
            int left = requirement.count() * runs;
            for (ItemStack stack : slots) {
                if (left <= 0)
                    break;
                if (stack.isEmpty() || !requirement.ingredient().test(stack))
                    continue;
                int moved = Math.min(left, stack.getCount());
                stack.shrink(moved);
                left -= moved;
            }
            if (left > 0)
                return false;
        }
        return true;
    }

    /** True if some ingredient of the recipe takes this stack. */
    public boolean uses(ItemStack stack) {
        for (Requirement requirement : requirements())
            if (requirement.ingredient().test(stack))
                return true;
        return false;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Blast smelting needs at least one item ingredient.");
        if (requirements().size() > MAX_KINDS)
            errors.add("Blast smelting has " + requirements().size() + " different ingredients, at most " + MAX_KINDS + " fit.");
        if (!fluidIngredients.isEmpty())
            errors.add("Blast smelting takes no fluid ingredient.");
        if (params.minTemperature < 0 || params.minTemperature > 1700)
            errors.add("Blast smelting min_temperature " + params.minTemperature + " is not in 0 to 1700.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return MAX_ITEMS;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    // ---- Per-RecipeManager cache --------------------------------------------------------------------------------

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<BlastSmeltingRecipe>> cachedRecipes = List.of();
    private static Set<Item> cachedItems = Set.of();

    /** Every blast smelting recipe, cached until the recipes are reloaded (a new RecipeManager). */
    public static List<RecipeHolder<BlastSmeltingRecipe>> all(Level level) {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(BlastFurnaces.BLAST_SMELTING.<SingleRecipeInput, BlastSmeltingRecipe>getType());
            Set<Item> items = new HashSet<>();
            for (RecipeHolder<BlastSmeltingRecipe> holder : cachedRecipes)
                for (Requirement requirement : holder.value().requirements())
                    for (ItemStack stack : requirement.ingredient().getItems())
                        items.add(stack.getItem());
            cachedItems = items;
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this stack as an ingredient (so it may go into an input slot). */
    public static boolean isIngredient(Level level, ItemStack stack) {
        all(level);
        return !stack.isEmpty() && cachedItems.contains(stack.getItem());
    }

    /** Create's serializer with our params ({@code min_temperature} rides along in the JSON and the packet). */
    public static class Serializer implements RecipeSerializer<BlastSmeltingRecipe> {

        private final MapCodec<BlastSmeltingRecipe> codec = ProcessingRecipe.codec(BlastSmeltingRecipe::new, BlastSmeltingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, BlastSmeltingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(BlastSmeltingRecipe::new, BlastSmeltingParams.STREAM_CODEC);

        @Override
        public MapCodec<BlastSmeltingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BlastSmeltingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
