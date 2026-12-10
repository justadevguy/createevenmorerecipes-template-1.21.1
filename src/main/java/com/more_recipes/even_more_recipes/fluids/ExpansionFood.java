package com.more_recipes.even_more_recipes.fluids;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Culinary items added to expand the bio/food fluids (Cream -> Butter, Maple Syrup, Vinegar).
 * Registered into the creative tab through {@link FluidExpansion#tabItems()}.
 */
public final class ExpansionFood {

    private ExpansionFood() {}

    public static final DeferredItem<Item> BUTTERED_BREAD = CreateEvenMoreRecipes.ITEMS.registerItem(
        "buttered_bread", Item::new, food(7, 0.6f));
    public static final DeferredItem<Item> BUTTERED_POTATO = CreateEvenMoreRecipes.ITEMS.registerItem(
        "buttered_potato", Item::new, food(7, 0.7f));
    public static final DeferredItem<Item> MAPLE_GLAZED_APPLE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "maple_glazed_apple", Item::new, food(6, 0.6f,
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 8 * 20, 0)));
    public static final DeferredItem<Item> MAPLE_PANCAKES = CreateEvenMoreRecipes.ITEMS.registerItem(
        "maple_pancakes", Item::new, food(8, 0.7f,
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 12 * 20, 0)));
    public static final DeferredItem<Item> PICKLED_KELP = CreateEvenMoreRecipes.ITEMS.registerItem(
        "pickled_kelp", Item::new, food(3, 0.5f,
            new MobEffectInstance(MobEffects.WATER_BREATHING, 10 * 20, 0)));
    public static final DeferredItem<Item> PICKLED_BEETROOT = CreateEvenMoreRecipes.ITEMS.registerItem(
        "pickled_beetroot", Item::new, food(4, 0.6f,
            new MobEffectInstance(MobEffects.REGENERATION, 4 * 20, 0)));
    public static final DeferredItem<Item> PICKLED_EGG = CreateEvenMoreRecipes.ITEMS.registerItem(
        "pickled_egg", Item::new, food(5, 0.6f,
            new MobEffectInstance(MobEffects.DIG_SPEED, 12 * 20, 0)));

    private static Item.Properties food(int nutrition, float saturation, MobEffectInstance... effects) {
        FoodProperties.Builder b = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
        for (MobEffectInstance effect : effects)
            b.effect(effect, 1.0f);
        return new Item.Properties().food(b.build());
    }

    /** Forces class loading during mod construction. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<Item> item : List.of(BUTTERED_BREAD, BUTTERED_POTATO, MAPLE_GLAZED_APPLE,
            MAPLE_PANCAKES, PICKLED_KELP, PICKLED_BEETROOT, PICKLED_EGG)) {
            items.add(item.toStack());
        }
        return items;
    }
}
