package com.more_recipes.even_more_recipes.maintenance;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/** The Maintenance update's buff items ({@link BuffItem}, one grade each), one block per stage. */
public final class MaintenanceItems {

    private static final List<DeferredItem<BuffItem>> ALL = new ArrayList<>();

    // ---- B1 Cooling -----------------------------------------------------------------------------------------------
    public static final DeferredItem<BuffItem> ICE_PACK = item(BuffGrades.ICE_PACK, false);
    public static final DeferredItem<BuffItem> PACKED_ICE_PACK = item(BuffGrades.PACKED_ICE_PACK, false);
    public static final DeferredItem<BuffItem> BLUE_ICE_PACK = item(BuffGrades.BLUE_ICE_PACK, false);

    private MaintenanceItems() {}

    private static DeferredItem<BuffItem> item(BuffGrade grade, boolean fireResistant) {
        Item.Properties props = new Item.Properties();
        if (fireResistant)
            props.fireResistant();
        DeferredItem<BuffItem> item = CreateEvenMoreRecipes.ITEMS.registerItem(grade.id(), p -> new BuffItem(p, grade), props);
        ALL.add(item);
        return item;
    }

    /** Every buff item, in registration order (also the creative tab order). */
    public static List<DeferredItem<BuffItem>> all() {
        return ALL;
    }

    static void init() {}

    static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BuffItem> item : ALL)
            items.add(item.toStack());
        return items;
    }
}
