package com.more_recipes.even_more_recipes.workshop.machine;

/**
 * How much a recipe of a type may hold. With it a recipe type needs no recipe class ({@link LimitedRecipe}):
 * <pre>{@code
 * public static final WorkshopRecipeType CONCHING =
 *     WorkshopRecipeType.create("conching", RecipeLimits.items(2, 3).withFluids(1, 0).withHeat());
 * }</pre>
 * Write it inline: {@code tools/check_limits.py} reads it.
 */
public record RecipeLimits(int itemsIn, int itemsOut, int fluidsIn, int fluidsOut, boolean heat) {

    public static RecipeLimits items(int in, int out) {
        return new RecipeLimits(in, out, 0, 0, false);
    }

    public RecipeLimits withFluids(int in, int out) {
        return new RecipeLimits(itemsIn, itemsOut, in, out, heat);
    }

    /** Recipes may have a {@code heat_requirement}. */
    public RecipeLimits withHeat() {
        return new RecipeLimits(itemsIn, itemsOut, fluidsIn, fluidsOut, true);
    }
}
