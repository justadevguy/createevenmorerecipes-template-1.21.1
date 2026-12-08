package com.more_recipes.even_more_recipes.redstone.retort;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.recipe.RetortingRecipe;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The retorting recipes with their ingredients merged into counted requirements (a repeated entry is a count), cached
 * per {@link RecipeManager}. Used by the Cinnabar Retort and the JEI page.
 */
public final class RetortRecipes {

    public record Requirement(Ingredient ingredient, int count) {}

    /** A recipe with its merged requirements. */
    public record Entry(RecipeHolder<RetortingRecipe> holder, List<Requirement> requirements) {

        public RetortingRecipe recipe() {
            return holder.value();
        }

        /** How many runs (0 to {@code cap}) the stacks hold the ingredients for; does not change them. */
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

        /** Takes {@code runs} runs of ingredients out of the stacks (changes them; test on a copy first). */
        public boolean take(List<ItemStack> slots, int runs) {
            for (Requirement requirement : requirements) {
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
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<Entry> cachedEntries = List.of();
    private static Set<Item> cachedItems = Set.of();

    private RetortRecipes() {}

    /** The merged requirements of one recipe. */
    public static List<Requirement> requirements(RetortingRecipe recipe) {
        List<Requirement> found = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            int index = -1;
            for (int i = 0; i < found.size(); i++)
                if (found.get(i).ingredient().equals(ingredient))
                    index = i;
            if (index < 0)
                found.add(new Requirement(ingredient, 1));
            else
                found.set(index, new Requirement(ingredient, found.get(index).count() + 1));
        }
        return List.copyOf(found);
    }

    /** Every retorting recipe, cached until the recipes reload. */
    public static List<Entry> all(Level level) {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            List<Entry> entries = new ArrayList<>();
            Set<Item> items = new HashSet<>();
            for (RecipeHolder<RetortingRecipe> holder : manager.getAllRecipesFor(
                RedstoneSynthesis.RETORTING.<SingleRecipeInput, RetortingRecipe>getType())) {
                Entry entry = new Entry(holder, requirements(holder.value()));
                entries.add(entry);
                for (Requirement requirement : entry.requirements())
                    for (ItemStack stack : requirement.ingredient().getItems())
                        items.add(stack.getItem());
            }
            cachedEntries = List.copyOf(entries);
            cachedItems = items;
            cachedManager = manager;
        }
        return cachedEntries;
    }

    /** True if some recipe takes this stack as an ingredient. */
    public static boolean isIngredient(Level level, ItemStack stack) {
        all(level);
        return !stack.isEmpty() && cachedItems.contains(stack.getItem());
    }
}
