package com.more_recipes.even_more_recipes.oilworks.units;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.oilworks.amine.AmineTreaters;
import com.more_recipes.even_more_recipes.oilworks.blending.BlendingTanks;
import com.more_recipes.even_more_recipes.oilworks.coker.Cokers;
import com.more_recipes.even_more_recipes.oilworks.desalter.Desalters;
import com.more_recipes.even_more_recipes.oilworks.fcc.CatalyticCrackers;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Oil Works S1 sub-holder: the five process units (Fluid Catalytic Cracker, Delayed Coker, Desalter, Amine Treater,
 * Fuel Blending Tank) with their Compressed tiers and the Parallel / Routed rows of the Cracker and the Blending Tank.
 * {@code OilWorks} hooks each method with one line.
 */
public final class OilUnits {

    private OilUnits() {}

    /** Mod constructor: loading the holders registers blocks, items, block entity types and the five recipe types. */
    public static void init() {
        ChemRecipe.Kind.values();
        CatalyticCrackers.init();
        Cokers.init();
        Desalters.init();
        AmineTreaters.init();
        BlendingTanks.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values. */
    public static void commonSetup() {
        CatalyticCrackers.commonSetup();
        Desalters.commonSetup();
        BlendingTanks.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CatalyticCrackers.registerCapabilities(event);
        Cokers.registerCapabilities(event);
        Desalters.registerCapabilities(event);
        AmineTreaters.registerCapabilities(event);
        BlendingTanks.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(CatalyticCrackers.tabItems());
        items.addAll(Cokers.tabItems());
        items.addAll(Desalters.tabItems());
        items.addAll(AmineTreaters.tabItems());
        items.addAll(BlendingTanks.tabItems());
        return items;
    }
}
