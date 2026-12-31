package com.more_recipes.even_more_recipes.fluids3;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Fluid Expansion III holder (see {@code guide/systems/fluid-expansion-3.md}). Hooked from {@code FluidExpansion} with one
 * line per method. Every chat registers in its own sub-holder (package {@code fluids3/<theme>/}) and adds ONE line per
 * method here. The fluids are {@link Fluids3} (generated); their buckets reach the creative tab through
 * {@code FluidExpansion.tabItems}.
 */
public final class FluidExpansion3 {
    private FluidExpansion3() {}

    public static void init() {
        Fluids3.init();
        com.more_recipes.even_more_recipes.fluids3.earth.Earth.init(); // chat 1
        com.more_recipes.even_more_recipes.fluids3.chem.Chem.init(); // chat 2
        com.more_recipes.even_more_recipes.fluids3.power.Power.init(); // chat 3
        com.more_recipes.even_more_recipes.fluids3.decor.Fe3Decor.init(); // chat 4
        // one line per chat sub-holder: Xxx.init();
    }

    public static void register(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.fluids3.earth.Earth.register(modEventBus); // chat 1
        com.more_recipes.even_more_recipes.fluids3.chem.Chem.register(modEventBus); // chat 2
        com.more_recipes.even_more_recipes.fluids3.power.Power.register(modEventBus); // chat 3
    }

    public static void commonSetup() {
        com.more_recipes.even_more_recipes.fluids3.earth.Earth.commonSetup(); // chat 1
        com.more_recipes.even_more_recipes.fluids3.chem.Chem.commonSetup(); // chat 2
        com.more_recipes.even_more_recipes.fluids3.power.Power.commonSetup(); // chat 3
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.fluids3.earth.Earth.registerCapabilities(event); // chat 1
        com.more_recipes.even_more_recipes.fluids3.chem.Chem.registerCapabilities(event); // chat 2
        com.more_recipes.even_more_recipes.fluids3.power.Power.registerCapabilities(event); // chat 3
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(com.more_recipes.even_more_recipes.fluids3.earth.Earth.tabItems()); // chat 1
        items.addAll(com.more_recipes.even_more_recipes.fluids3.chem.Chem.tabItems()); // chat 2
        items.addAll(com.more_recipes.even_more_recipes.fluids3.power.Power.tabItems()); // chat 3
        items.addAll(com.more_recipes.even_more_recipes.fluids3.decor.Fe3Decor.tabItems()); // chat 4
        return items;
    }
}
