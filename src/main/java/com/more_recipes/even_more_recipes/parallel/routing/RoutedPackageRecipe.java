package com.more_recipes.even_more_recipes.parallel.routing;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Marker "recipe" for a Routed Deployer working on a package on a belt or Depot. It never goes in the recipe manager:
 * {@link RoutedDeploying} hands it to Create's deployer recipe search when a lane accepts the package, and
 * {@code BeltDeployerCallbacksMixin} recognises it and opens, deploys onto and repacks the package.
 */
public final class RoutedPackageRecipe implements Recipe<RecipeInput> {

    /** Above Create's own deploying recipes (100 for sequenced assembly). */
    public static final int PRIORITY = 200;
    public static final RoutedPackageRecipe INSTANCE = new RoutedPackageRecipe();
    public static final RecipeHolder<RoutedPackageRecipe> HOLDER = new RecipeHolder<>(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "routed_package"), INSTANCE);
    private static final RecipeType<RoutedPackageRecipe> TYPE =
        RecipeType.simple(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "routed_package"));

    private RoutedPackageRecipe() {}

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return null; // never serialised: it isn't in the recipe manager
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }
}
