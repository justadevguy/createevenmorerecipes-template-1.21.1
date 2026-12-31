package com.more_recipes.even_more_recipes.culinary.mithai;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/** The gulab jamun foods and ingredients. Mirrored by {@code tools/culinary/culinary_mithai_table.py} ({@code check_food.py}). */
public final class MithaiFoods {

    private static final List<DeferredItem<Item>> ALL = new ArrayList<>();

    public static final DeferredItem<Item> GULAB_JAMUN = dish("gulab_jamun", 6, 0.6f);
    public static final DeferredItem<Item> KALA_JAMUN = dish("kala_jamun", 7, 0.6f);
    public static final DeferredItem<Item> STUFFED_GULAB_JAMUN = dish("stuffed_gulab_jamun", 8, 0.7f);
    public static final DeferredItem<Item> JAMUN_SUNDAE = dish("jamun_sundae", 12, 0.8f);
    public static final DeferredItem<Item> SYRUP_BABA = dish("syrup_baba", 7, 0.6f);
    public static final DeferredItem<Item> APPLE_MURABBA = dish("apple_murabba", 5, 0.5f);
    public static final DeferredItem<Item> CARROT_MURABBA = dish("carrot_murabba", 5, 0.5f);

    public static final DeferredItem<Item> KHOA = ingredient("khoa");
    public static final DeferredItem<Item> JAMUN_DOUGH = ingredient("jamun_dough");
    public static final DeferredItem<Item> STUFFED_JAMUN_DOUGH = ingredient("stuffed_jamun_dough");
    public static final DeferredItem<Item> FRIED_JAMUN = ingredient("fried_jamun");
    public static final DeferredItem<Item> DARK_FRIED_JAMUN = ingredient("dark_fried_jamun");
    public static final DeferredItem<Item> STUFFED_FRIED_JAMUN = ingredient("stuffed_fried_jamun");
    public static final DeferredItem<Item> ROSE_WATER = ingredient("rose_water");

    private MithaiFoods() {}

    private static DeferredItem<Item> dish(String id, int nutrition, float saturation) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerItem(id, Item::new, new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
        ALL.add(item);
        return item;
    }

    private static DeferredItem<Item> ingredient(String id) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
        ALL.add(item);
        return item;
    }

    /** Loading the class registers the items. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return ALL.stream().map(DeferredItem::toStack).toList();
    }
}
