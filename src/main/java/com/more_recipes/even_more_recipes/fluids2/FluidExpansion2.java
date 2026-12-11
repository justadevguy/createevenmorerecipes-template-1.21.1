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
        // one line per stage sub-holder: Xxx.init();
    }

    /** Mod constructor: our own registers (data attachments, features, ...). */
    public static void register(IEventBus modEventBus) {
        // one line per stage sub-holder: Xxx.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        // one line per stage sub-holder: Xxx.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // one line per stage sub-holder: Xxx.registerCapabilities(event);
    }

    /** Creative tab entries (fluid buckets are added by FluidExpansion). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        // one line per stage sub-holder: items.addAll(Xxx.tabItems());
        return items;
    }
}
