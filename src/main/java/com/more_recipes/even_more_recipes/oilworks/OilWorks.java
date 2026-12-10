package com.more_recipes.even_more_recipes.oilworks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Oil Works update holder (see {@code guide/systems/oilworks.md}). Hooked from {@code FluidExpansion} with one line per
 * method. Every stage registers in its own sub-holder and adds ONE line per method here, so parallel stages only add lines.
 * The fluids themselves are {@code ExpansionFluids} entries (their buckets reach the tab through FluidExpansion).
 */
public final class OilWorks {
    private OilWorks() {}

    /** Mod constructor: loading the sub-holders registers blocks, items, block entity types and recipe types. */
    public static void init() {
        // one line per stage sub-holder: Xxx.init();
        com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums.init(); // S3
        com.more_recipes.even_more_recipes.oilworks.fuel.OilFuel.init(); // S3
    }

    /** Mod constructor: our own registers (data attachments, features, ...). */
    public static void register(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.oilworks.fuel.OilFuel.register(modEventBus); // S3
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums.commonSetup(); // S3
        com.more_recipes.even_more_recipes.oilworks.fuel.OilFuel.commonSetup(); // S3
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums.registerCapabilities(event); // S3
        com.more_recipes.even_more_recipes.oilworks.fuel.OilFuel.registerCapabilities(event); // S3
    }

    /** Creative tab entries (fluid buckets are added by FluidExpansion). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums.tabItems()); // S3
        items.addAll(com.more_recipes.even_more_recipes.oilworks.fuel.OilFuel.tabItems()); // S3
        return items;
    }
}
