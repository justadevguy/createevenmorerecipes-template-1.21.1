package com.more_recipes.even_more_recipes.fluids4;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Fluid Expansion IV holder (see {@code guide/systems/fluid-expansion-4.md}). Hooked from {@code FluidExpansion} with one line
 * per method. Every chat registers in its own sub-holder (package {@code fluids4/<theme>/}) and adds ONE line per method here.
 * The fluids are {@link Fluids4} (generated); their buckets reach the creative tab through {@code FluidExpansion.tabItems}.
 */
public final class FluidExpansion4 {
    private FluidExpansion4() {}

    public static void init() {
        Fluids4.init();
        com.more_recipes.even_more_recipes.fluids4.air.Air.init(); // chat 1
        com.more_recipes.even_more_recipes.fluids4.bio.Bio.init(); // chat 2
        com.more_recipes.even_more_recipes.fluids4.chips.Chips.init(); // chat 3
        com.more_recipes.even_more_recipes.fluids4.glass.Glass.init(); // chat 4
        com.more_recipes.even_more_recipes.fluids4.decor.Fe4Decor.init(); // chat 5
        // one line per chat sub-holder: Xxx.init();
    }

    public static void commonSetup() {
        com.more_recipes.even_more_recipes.fluids4.air.Air.commonSetup(); // chat 1
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.fluids4.air.Air.registerCapabilities(event); // chat 1
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(com.more_recipes.even_more_recipes.fluids4.air.Air.tabItems()); // chat 1
        items.addAll(com.more_recipes.even_more_recipes.fluids4.bio.Bio.tabItems()); // chat 2
        items.addAll(com.more_recipes.even_more_recipes.fluids4.chips.Chips.tabItems()); // chat 3
        items.addAll(com.more_recipes.even_more_recipes.fluids4.glass.Glass.tabItems()); // chat 4
        items.addAll(com.more_recipes.even_more_recipes.fluids4.decor.Fe4Decor.tabItems()); // chat 5
        return items;
    }
}
