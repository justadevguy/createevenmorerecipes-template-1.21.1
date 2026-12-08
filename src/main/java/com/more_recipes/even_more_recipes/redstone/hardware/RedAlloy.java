package com.more_recipes.even_more_recipes.redstone.hardware;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/** Redstone Synthesis R8: Red Alloy (1 copper + 4 redstone) and its sheet and wire. See guide/systems/redstone.md. */
public final class RedAlloy {

    /** Tag {@code c:ingots/red_alloy}. */
    public static final DeferredItem<Item> RED_ALLOY_INGOT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("red_alloy_ingot");
    /** Tag {@code c:plates/red_alloy}. */
    public static final DeferredItem<Item> RED_ALLOY_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("red_alloy_sheet");
    /** Tag {@code c:wires/red_alloy}. */
    public static final DeferredItem<Item> RED_ALLOY_WIRE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("red_alloy_wire");

    private RedAlloy() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(RED_ALLOY_INGOT.toStack());
        items.add(RED_ALLOY_SHEET.toStack());
        items.add(RED_ALLOY_WIRE.toStack());
        return items;
    }
}
