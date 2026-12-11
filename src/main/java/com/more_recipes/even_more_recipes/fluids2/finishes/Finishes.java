package com.more_recipes.even_more_recipes.fluids2.finishes;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.painter.Paints;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Stage X3 of Fluid Expansion II (Line 3 Paints and Finishes + Line 9 Noble Gases): the Spray Painter and painted decor
 * ({@link Paints}). One hook line per method in {@code FluidExpansion2}.
 */
public final class Finishes {

    private Finishes() {}

    public static void init() {
        Paints.init();
    }

    public static void commonSetup() {
        Paints.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Paints.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        return new ArrayList<>(Paints.tabItems());
    }
}
