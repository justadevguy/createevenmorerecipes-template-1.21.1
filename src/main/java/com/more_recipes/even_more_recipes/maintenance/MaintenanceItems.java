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

    // ---- B2 Damping ------------------------------------------------------------------------------------------------
    public static final DeferredItem<BuffItem> FELT_PAD = item(BuffGrades.FELT_PAD, false);
    public static final DeferredItem<BuffItem> CORK_MOUNT = item(BuffGrades.CORK_MOUNT, false);
    public static final DeferredItem<BuffItem> SPRING_MOUNT = item(BuffGrades.SPRING_MOUNT, false);
    public static final DeferredItem<BuffItem> RUBBER_ISOLATOR = item(BuffGrades.RUBBER_ISOLATOR, false); // B12

    // ---- B4 Fuel Economy -------------------------------------------------------------------------------------------
    public static final DeferredItem<BuffItem> FUEL_STABILIZER = item(BuffGrades.FUEL_STABILIZER, false);
    public static final DeferredItem<BuffItem> COMBUSTION_CATALYST = item(BuffGrades.COMBUSTION_CATALYST, false);
    public static final DeferredItem<BuffItem> BLAZING_ADDITIVE = item(BuffGrades.BLAZING_ADDITIVE, true);

    // ---- B5 Overdrive ----------------------------------------------------------------------------------------------
    public static final DeferredItem<BuffItem> OVERDRIVE_CHARGE = item(BuffGrades.OVERDRIVE_CHARGE, false);
    public static final DeferredItem<BuffItem> SUPERCHARGED_OVERDRIVE_CHARGE = item(BuffGrades.SUPERCHARGED_OVERDRIVE_CHARGE, false);

    // ---- B6 Byproduct Recovery --------------------------------------------------------------------------------------
    public static final DeferredItem<BuffItem> SORTING_REAGENT = item(BuffGrades.SORTING_REAGENT, false);
    public static final DeferredItem<BuffItem> REFINING_REAGENT = item(BuffGrades.REFINING_REAGENT, false);
    public static final DeferredItem<BuffItem> ZEOLITE_REAGENT = item(BuffGrades.ZEOLITE_REAGENT, false); // B12
    public static final DeferredItem<BuffItem> PRISMATIC_REAGENT = item(BuffGrades.PRISMATIC_REAGENT, false);

    // ---- Nature: Fertile packs (farming area machines) -------------------------------------------------------------
    public static final DeferredItem<BuffItem> NUTRIENT_PACK = item(BuffGrades.NUTRIENT_PACK, false);
    public static final DeferredItem<BuffItem> NITRATE_PACK = item(BuffGrades.NITRATE_PACK, false);
    public static final DeferredItem<BuffItem> PHOSPHATE_PACK = item(BuffGrades.PHOSPHATE_PACK, false);
    public static final DeferredItem<BuffItem> GUANO_PACK = item(BuffGrades.GUANO_PACK, false);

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
