package com.more_recipes.even_more_recipes.util;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/** The plain foods and ingredients of one food class: registers them and lists them for the creative tab. */
public final class FoodSet {

    private final List<DeferredItem<Item>> dishes = new ArrayList<>();
    private final List<DeferredItem<Item>> ingredients = new ArrayList<>();

    public DeferredItem<Item> dish(String id, int nutrition, float saturation) {
        return dish(id, new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
    }

    /** A food with its own item properties (stack size, a container it gives back). */
    public DeferredItem<Item> dish(String id, Item.Properties properties) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerItem(id, Item::new, properties);
        dishes.add(item);
        return item;
    }

    public DeferredItem<Item> ingredient(String id) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
        ingredients.add(item);
        return item;
    }

    /** Ingredients first, then dishes, each in registration order. */
    public List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<Item> item : ingredients)
            items.add(item.toStack());
        for (DeferredItem<Item> item : dishes)
            items.add(item.toStack());
        return items;
    }
}
