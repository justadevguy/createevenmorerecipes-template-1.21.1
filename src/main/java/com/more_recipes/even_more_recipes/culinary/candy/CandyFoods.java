package com.more_recipes.even_more_recipes.culinary.candy;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/** The candy works sweets. Mirrored by {@code tools/culinary/culinary_candy_table.py} ({@code check_food.py}). */
public final class CandyFoods {

    private static final List<DeferredItem<Item>> ALL = new ArrayList<>();

    public static final DeferredItem<Item> PINK_COTTON_CANDY = dish("pink_cotton_candy", 3, 0.2f);
    public static final DeferredItem<Item> BLUE_COTTON_CANDY = dish("blue_cotton_candy", 3, 0.2f);
    public static final DeferredItem<Item> GOLDEN_COTTON_CANDY = dish("golden_cotton_candy", 4, 0.3f);
    public static final DeferredItem<Item> VANILLA_TAFFY = dish("vanilla_taffy", 4, 0.3f);
    public static final DeferredItem<Item> BERRY_TAFFY = dish("berry_taffy", 4, 0.3f);
    public static final DeferredItem<Item> CHOCOLATE_TAFFY = dish("chocolate_taffy", 5, 0.3f);
    public static final DeferredItem<Item> CANDY_CANE = dish("candy_cane", 3, 0.2f);
    public static final DeferredItem<Item> CLEAR_ROCK_CANDY = dish("clear_rock_candy", 3, 0.2f);
    public static final DeferredItem<Item> BERRY_ROCK_CANDY = dish("berry_rock_candy", 4, 0.3f);
    public static final DeferredItem<Item> AMBER_ROCK_CANDY = dish("amber_rock_candy", 4, 0.3f);
    public static final DeferredItem<Item> JAWBREAKER = dish("jawbreaker", 4, 0.4f);
    public static final DeferredItem<Item> GUMMY_WORMS = dish("gummy_worms", 3, 0.3f);
    public static final DeferredItem<Item> APPLE_JELLY = dish("apple_jelly", 4, 0.4f);
    public static final DeferredItem<Item> GRAPE_GUMDROP = dish("grape_gumdrop", 4, 0.4f);

    private CandyFoods() {}

    private static DeferredItem<Item> dish(String id, int nutrition, float saturation) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id, new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
        ALL.add(item);
        return item;
    }

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return ALL.stream().map(DeferredItem::toStack).toList();
    }
}
