package com.more_recipes.even_more_recipes.culinary.frozen;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/** The frozen parlour foods. Mirrored by {@code tools/culinary/culinary_frozen_table.py} ({@code check_food.py}). */
public final class FrozenFoods {

    private static final List<DeferredItem<Item>> ALL = new ArrayList<>();

    public static final DeferredItem<Item> VANILLA_GELATO = dish("vanilla_gelato", 5, 0.5f);
    public static final DeferredItem<Item> CHOCOLATE_GELATO = dish("chocolate_gelato", 6, 0.5f);
    public static final DeferredItem<Item> STRACCIATELLA_GELATO = dish("stracciatella_gelato", 7, 0.5f);
    public static final DeferredItem<Item> BERRY_GELATO = dish("berry_gelato", 5, 0.5f);
    public static final DeferredItem<Item> MATCHA_GELATO = dish("matcha_gelato", 6, 0.5f);
    public static final DeferredItem<Item> CARAMEL_GELATO = dish("caramel_gelato", 6, 0.5f);
    public static final DeferredItem<Item> VANILLA_SOFT_SERVE = dish("vanilla_soft_serve", 6, 0.5f);
    public static final DeferredItem<Item> CHOCOLATE_SOFT_SERVE = dish("chocolate_soft_serve", 7, 0.5f);
    public static final DeferredItem<Item> SWIRL_SOFT_SERVE = dish("swirl_soft_serve", 8, 0.5f);
    public static final DeferredItem<Item> MATCHA_SOFT_SERVE = dish("matcha_soft_serve", 7, 0.5f);
    public static final DeferredItem<Item> WAFFLE_CONE = dish("waffle_cone", 2, 0.4f);
    public static final DeferredItem<Item> CHOCOLATE_CONE = dish("chocolate_cone", 4, 0.4f);
    public static final DeferredItem<Item> BERRY_SHAVED_ICE = dish("berry_shaved_ice", 3, 0.3f);
    public static final DeferredItem<Item> MELON_SHAVED_ICE = dish("melon_shaved_ice", 3, 0.3f);
    public static final DeferredItem<Item> CARAMEL_SHAVED_ICE = dish("caramel_shaved_ice", 4, 0.3f);
    public static final DeferredItem<Item> MATCHA_SHAVED_ICE = dish("matcha_shaved_ice", 4, 0.3f);
    public static final DeferredItem<Item> VANILLA_ICE_CREAM_SANDWICH = dish("vanilla_ice_cream_sandwich", 9, 0.6f);
    public static final DeferredItem<Item> CHOCOLATE_ICE_CREAM_SANDWICH = dish("chocolate_ice_cream_sandwich", 10, 0.6f);
    public static final DeferredItem<Item> CHOC_ICE = dish("choc_ice", 7, 0.5f);
    public static final DeferredItem<Item> BERRY_CHOC_BAR = dish("berry_choc_bar", 7, 0.5f);

    private FrozenFoods() {}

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
