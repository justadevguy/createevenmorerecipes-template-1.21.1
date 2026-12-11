package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** The aging recipes of a level, those with more ingredients first, cached per recipe manager (server and client differ). */
public final class AgingRecipes {

    private static final Map<RecipeManager, List<RecipeHolder<AgingRecipe>>> CACHE =
        Collections.synchronizedMap(new WeakHashMap<>());

    private AgingRecipes() {}

    public static List<RecipeHolder<AgingRecipe>> all(Level level) {
        RecipeManager manager = level.getRecipeManager();
        List<RecipeHolder<AgingRecipe>> cached = CACHE.get(manager);
        if (cached == null) {
            List<RecipeHolder<AgingRecipe>> all = new ArrayList<>(
                manager.getAllRecipesFor(Casks.AGING.<SingleRecipeInput, AgingRecipe>getType()));
            all.sort(Comparator
                .comparingInt((RecipeHolder<AgingRecipe> h) -> -(h.value().getIngredients().size()
                    + h.value().getFluidIngredients().size()))
                .thenComparing(h -> h.id().toString()));
            cached = List.copyOf(all);
            CACHE.put(manager, cached);
        }
        return cached;
    }
}
