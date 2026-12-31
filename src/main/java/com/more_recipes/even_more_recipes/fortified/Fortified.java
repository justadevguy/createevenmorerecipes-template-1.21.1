package com.more_recipes.even_more_recipes.fortified;

import java.util.List;

import com.more_recipes.even_more_recipes.fortified.decor.FortifiedDecor;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

import net.minecraft.world.item.ItemStack;

/**
 * Fortified Steel: the main-line metal between Steel and Titanium. Its part set is {@code UtilityMetal.FORTIFIED_STEEL};
 * this holder registers its molten fluid (90 mB = 1 ingot, remelts superheated, casts in the Slag Molds) and, through
 * {@link FortifiedDecor}, its casing and industrial decor. The Bearing Kit and Gearset are in {@code MachineUpgrades}.
 * Recipes, advancements and lang come from {@code tools/fortified/}; see {@code guide/systems/fortified.md}.
 */
public final class Fortified {

    /** Molten Fortified Steel (90 mB = 1 ingot): remelts from ingots, casts in the Slag Molds. */
    public static final OreProcessing.Slurry MOLTEN_FORTIFIED_STEEL = OreProcessing.molten("molten_fortified_steel", 0xFF5E9C98);

    private Fortified() {}

    /** Called from {@code CreateEvenMoreRecipes}: loading the class registers the fluid and the decor. */
    public static void init() {
        FortifiedDecor.init();
    }

    /** Called from {@code CreateEvenMoreRecipes.commonSetup} (inside {@code enqueueWork}): the encasing variants. */
    public static void commonSetup() {
        FortifiedDecor.commonSetup();
    }

    /** The decor, for the mod's creative tab (the part set is listed by the utility alloys). */
    public static List<ItemStack> tabItems() {
        return FortifiedDecor.tabItems();
    }
}
