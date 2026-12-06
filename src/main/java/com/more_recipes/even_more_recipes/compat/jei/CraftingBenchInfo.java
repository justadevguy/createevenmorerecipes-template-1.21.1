package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.frontier.bench.CraftingBenches;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI for the Brass Crafting Bench: its info page ({@code createevenmorerecipes.info.frontier.brass_crafting_bench};
 * numbers copied by hand from {@code BrassCraftingBenchBlockEntity}) and its place as a catalyst of the vanilla
 * crafting page. There is no recipe transfer: the grid is filled by automation or by hand.
 */
final class CraftingBenchInfo {

    private CraftingBenchInfo() {}

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(CraftingBenches.BENCH_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.frontier.brass_crafting_bench"));
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(RecipeTypes.CRAFTING, CraftingBenches.BENCH_ITEM.get());
    }
}
