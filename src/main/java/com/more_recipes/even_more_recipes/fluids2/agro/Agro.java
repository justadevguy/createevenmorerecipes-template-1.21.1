package com.more_recipes.even_more_recipes.fluids2.agro;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.digester.Digesting;
import com.more_recipes.even_more_recipes.fluids2.osmosis.Osmosis;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Stage X4 of Fluid Expansion II: Line 5 Agrochemistry and Sewage, Line 6 Biorefinery. One hook line per method in
 * {@code FluidExpansion2}; each machine group is its own sub-holder.
 */
public final class Agro {

    private Agro() {}

    public static void init() {
        Digesting.init();
        Osmosis.init();
    }

    public static void commonSetup() {
        Digesting.commonSetup();
        Osmosis.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Digesting.registerCapabilities(event);
        Osmosis.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Digesting.tabItems());
        items.addAll(Osmosis.tabItems());
        return items;
    }
}
