package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The three container items of Culinary II chat 5 (table {@code PACKED}): Lunch Box (1 row of food), Thermos (1 row of drinks) and
 * Picnic Basket (2 rows of food and drinks). See {@link PackedFoodItem}.
 */
public final class Packed {

    private static final List<DeferredItem<PackedFoodItem>> ITEMS = new ArrayList<>();

    public static final DeferredItem<PackedFoodItem> LUNCH_BOX = packed("lunch_box", 1, PackedFoodItem.Kind.FOOD);
    public static final DeferredItem<PackedFoodItem> THERMOS = packed("thermos", 1, PackedFoodItem.Kind.DRINK);
    public static final DeferredItem<PackedFoodItem> PICNIC_BASKET = packed("picnic_basket", 2, PackedFoodItem.Kind.BOTH);

    private Packed() {}

    private static DeferredItem<PackedFoodItem> packed(String id, int rows, PackedFoodItem.Kind kind) {
        DeferredItem<PackedFoodItem> item = CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new PackedFoodItem(props, rows, kind),
            new Item.Properties().stacksTo(1));
        ITEMS.add(item);
        return item;
    }

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<PackedFoodItem> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
