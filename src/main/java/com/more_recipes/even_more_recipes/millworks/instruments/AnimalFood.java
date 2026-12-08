package com.more_recipes.even_more_recipes.millworks.instruments;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Which items the Feeding Trough accepts: the item tag {@code createevenmorerecipes:feeding_trough_food}, which holds
 * vanilla's per-animal breeding food tags ({@code #minecraft:cow_food}, ...). Modpacks add modded food to it. Whether a
 * given animal eats a given item is still asked of the animal ({@code Animal.isFood}) when breeding.
 */
final class AnimalFood {

    static final TagKey<Item> TAG = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "feeding_trough_food"));

    static boolean isFood(Level level, ItemStack stack) {
        return !stack.isEmpty() && stack.is(TAG);
    }

    private AnimalFood() {}
}
