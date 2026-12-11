package com.more_recipes.even_more_recipes.fluids2.finishes;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.dewar.Dewars;
import com.more_recipes.even_more_recipes.fluids2.floodlight.Floodlights;
import com.more_recipes.even_more_recipes.fluids2.neon.NeonTubes;
import com.more_recipes.even_more_recipes.fluids2.painter.Paints;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Stage X3 of Fluid Expansion II (Line 3 Paints and Finishes + Line 9 Noble Gases): the Spray Painter and painted decor
 * ({@link Paints}), the Cryo Dewars ({@link Dewars}), the Neon Tubes and Krypton Glass ({@link NeonTubes}) and the Xenon
 * Floodlight ({@link Floodlights}). One hook line per method in {@code FluidExpansion2}.
 */
public final class Finishes {

    private Finishes() {}

    public static void init() {
        Paints.init();
        Dewars.init();
        NeonTubes.init();
        Floodlights.init();
    }

    public static void register(IEventBus modEventBus) {
        Dewars.register(modEventBus);
    }

    public static void commonSetup() {
        Paints.commonSetup();
        Dewars.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Paints.registerCapabilities(event);
        Dewars.registerCapabilities(event);
        Floodlights.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Paints.tabItems());
        items.addAll(Dewars.tabItems());
        items.addAll(NeonTubes.tabItems());
        items.addAll(Floodlights.tabItems());
        return items;
    }
}
