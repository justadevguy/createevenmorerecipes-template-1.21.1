package com.more_recipes.even_more_recipes.industry;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Industry update: mid (Steel) and late (Blazesteel) machines, built in stages. This holder owns the shared
 * parts (Hardened Steel and the Blazesteel Rod), the fluids ({@link IndustryFluids}) and the hook points; every
 * machine will get its own sub-package with a sub-holder, hooked in with ONE line in each method below (and one in
 * {@code client/IndustryClient}), as in the Workshop. The parts have no recipes yet: later machines make them.
 */
public final class Industry {

    /** Tempered sheet: made by quenching Steel Sheets in coolant (later stage). Tag {@code c:plates/hardened_steel}. */
    public static final DeferredItem<Item> HARDENED_STEEL_SHEET =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hardened_steel_sheet");
    /** Tag {@code c:gears/hardened_steel}. */
    public static final DeferredItem<Item> HARDENED_STEEL_GEAR =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hardened_steel_gear");
    /** Fire resistant, like the other Blazesteel items. Tag {@code c:rods/blazesteel}. */
    public static final DeferredItem<Item> BLAZESTEEL_ROD =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("blazesteel_rod", new Item.Properties().fireResistant());

    private Industry() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items and block entities. */
    public static void init() {
        IndustryFluids.init();
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(HARDENED_STEEL_SHEET.toStack());
        items.add(HARDENED_STEEL_GEAR.toStack());
        items.add(BLAZESTEEL_ROD.toStack());
        return items;
    }
}
