package com.more_recipes.even_more_recipes.fluids2;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Fluid Expansion II holder (see {@code guide/systems/fluid-expansion-2.md}). Hooked from {@code FluidExpansion} with one
 * line per method. Every stage registers in its own sub-holder (package {@code fluids2/<machine>/}) and adds ONE line per
 * method here, so parallel stages only add lines. The fluids are {@link Fluids2} (generated); their buckets reach the
 * creative tab through {@code FluidExpansion.tabItems}.
 */
public final class FluidExpansion2 {
    private FluidExpansion2() {}

    /** Mod constructor: loading the sub-holders registers blocks, items, block entity types and recipe types. */
    public static void init() {
        Fluids2.init();
        com.more_recipes.even_more_recipes.fluids2.brewing.Brewery.init(); // X1a
        com.more_recipes.even_more_recipes.fluids2.Cellar.init(); // X1b
        com.more_recipes.even_more_recipes.fluids2.polymers.Polymers.init(); // X2
        com.more_recipes.even_more_recipes.fluids2.alchemy.Alchemy.init(); // X5
        com.more_recipes.even_more_recipes.fluids2.finishes.Finishes.init(); // X3
        com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics.init(); // X6
        com.more_recipes.even_more_recipes.fluids2.agro.Agro.init(); // X4
        // one line per stage sub-holder: Xxx.init();
    }

    /** Mod constructor: our own registers (data attachments, features, ...). */
    public static void register(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.fluids2.brewing.Brewery.register(modEventBus); // X1a
        com.more_recipes.even_more_recipes.fluids2.Cellar.register(modEventBus); // X1b
        com.more_recipes.even_more_recipes.fluids2.alchemy.Alchemy.register(modEventBus); // X5
        com.more_recipes.even_more_recipes.fluids2.finishes.Finishes.register(modEventBus); // X3
        com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics.register(modEventBus); // X6
        // one line per stage sub-holder: Xxx.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        com.more_recipes.even_more_recipes.fluids2.brewing.Brewery.commonSetup(); // X1a
        com.more_recipes.even_more_recipes.fluids2.Cellar.commonSetup(); // X1b
        com.more_recipes.even_more_recipes.fluids2.polymers.Polymers.commonSetup(); // X2
        com.more_recipes.even_more_recipes.fluids2.alchemy.Alchemy.commonSetup(); // X5
        com.more_recipes.even_more_recipes.fluids2.finishes.Finishes.commonSetup(); // X3
        com.more_recipes.even_more_recipes.fluids2.fuels.Fe2Fuels.commonSetup(); // X7
        com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics.commonSetup(); // X6
        com.more_recipes.even_more_recipes.fluids2.agro.Agro.commonSetup(); // X4
        // one line per stage sub-holder: Xxx.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.fluids2.brewing.Brewery.registerCapabilities(event); // X1a
        com.more_recipes.even_more_recipes.fluids2.Cellar.registerCapabilities(event); // X1b
        com.more_recipes.even_more_recipes.fluids2.polymers.Polymers.registerCapabilities(event); // X2
        com.more_recipes.even_more_recipes.fluids2.alchemy.Alchemy.registerCapabilities(event); // X5
        com.more_recipes.even_more_recipes.fluids2.finishes.Finishes.registerCapabilities(event); // X3
        com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics.registerCapabilities(event); // X6
        com.more_recipes.even_more_recipes.fluids2.agro.Agro.registerCapabilities(event); // X4
        // one line per stage sub-holder: Xxx.registerCapabilities(event);
    }

    /** Creative tab entries (fluid buckets are added by FluidExpansion). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(com.more_recipes.even_more_recipes.fluids2.brewing.Brewery.tabItems()); // X1a
        items.addAll(com.more_recipes.even_more_recipes.fluids2.Cellar.tabItems()); // X1b
        items.addAll(com.more_recipes.even_more_recipes.fluids2.polymers.Polymers.tabItems()); // X2
        items.addAll(com.more_recipes.even_more_recipes.fluids2.alchemy.Alchemy.tabItems()); // X5
        items.addAll(com.more_recipes.even_more_recipes.fluids2.finishes.Finishes.tabItems()); // X3
        items.addAll(com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics.tabItems()); // X6
        items.addAll(com.more_recipes.even_more_recipes.fluids2.agro.Agro.tabItems()); // X4
        // one line per stage sub-holder: items.addAll(Xxx.tabItems());
        return items;
    }
}
