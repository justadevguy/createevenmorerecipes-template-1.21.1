package com.more_recipes.even_more_recipes.fluids2.polymers;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.construction.Construction;
import com.more_recipes.even_more_recipes.fluids2.foam.Foam;
import com.more_recipes.even_more_recipes.fluids2.layup.Layup;
import com.more_recipes.even_more_recipes.fluids2.molder.Molding;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Stage X2 of Fluid Expansion II (Line 2 Polymers + Line 4 Construction): the Injection Molder family ({@link Molding}),
 * the Fiberglass Layup Table ({@link Layup}), the Foam Sprayer ({@link Foam}) and the construction blocks and Liquid
 * Sprayer modes ({@link Construction}). One hook line per method in {@code FluidExpansion2}.
 */
public final class Polymers {

    private Polymers() {}

    public static void init() {
        Molding.init();
        Layup.init();
        Foam.init();
        Construction.init();
    }

    public static void commonSetup() {
        Molding.commonSetup();
        Layup.commonSetup();
        Foam.commonSetup();
        Construction.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Molding.registerCapabilities(event);
        Layup.registerCapabilities(event);
        Foam.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Molding.tabItems());
        items.addAll(Layup.tabItems());
        items.addAll(Foam.tabItems());
        items.addAll(Construction.tabItems());
        return items;
    }
}
