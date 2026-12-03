package com.more_recipes.even_more_recipes.tacz;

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
 * Marker "recipe" for a Deployer loading ammo into a gun or Ammo Box on a belt or Depot. It never goes in the
 * recipe manager: AmmoLoading hands it to Create's deployer recipe search, and BeltDeployerCallbacksMixin
 * recognises it and does the loading (the amount depends on both items, which a data recipe can't express).
 */
public final class AmmoLoadingRecipe implements Recipe<RecipeInput> {

    public static final int PRIORITY = 150;
    public static final AmmoLoadingRecipe INSTANCE = new AmmoLoadingRecipe();
    public static final RecipeHolder<AmmoLoadingRecipe> HOLDER = new RecipeHolder<>(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "ammo_loading"), INSTANCE);
    private static final RecipeType<AmmoLoadingRecipe> TYPE =
        RecipeType.simple(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "ammo_loading"));

    private AmmoLoadingRecipe() {}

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
