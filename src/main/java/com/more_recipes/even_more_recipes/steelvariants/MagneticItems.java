package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** {@code #createevenmorerecipes:magnetic}: what the Belt Puller, the Crane and the Billet Heater take (iron and its magnetic steels). */
public final class MagneticItems {

    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "magnetic"));

    private MagneticItems() {}

    public static boolean is(ItemStack stack) {
        return !stack.isEmpty() && stack.is(TAG);
    }
}
