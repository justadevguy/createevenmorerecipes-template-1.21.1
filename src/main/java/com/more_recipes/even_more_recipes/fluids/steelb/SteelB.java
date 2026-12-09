package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cooling_tower.CoolingTowers;
import com.more_recipes.even_more_recipes.fluids.cracker.SteamCrackers;
import com.more_recipes.even_more_recipes.fluids.hydrotreater.Hydrotreaters;
import com.more_recipes.even_more_recipes.fluids.polymerizer.Polymerizers;
import com.more_recipes.even_more_recipes.fluids.prilling.PrillingTowers;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Fluid Expansion F5b sub-holder: the Hydrotreater (S3), Steam Cracker (S4), Polymerizer (S5), Prilling Tower (S6) and
 * Cooling Tower (S7). {@link FluidExpansion} hooks each method with one line.
 */
public final class SteelB {

    private SteelB() {}

    /** Mod constructor: loading the holders registers blocks, items, block entity types and the four recipe types. */
    public static void init() {
        ChemRecipe.Kind.values();
        Hydrotreaters.init();
        SteamCrackers.init();
        Polymerizers.init();
        PrillingTowers.init();
        CoolingTowers.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values. */
    public static void commonSetup() {
        Hydrotreaters.commonSetup();
        Polymerizers.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Hydrotreaters.registerCapabilities(event);
        SteamCrackers.registerCapabilities(event);
        Polymerizers.registerCapabilities(event);
        PrillingTowers.registerCapabilities(event);
        CoolingTowers.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(Hydrotreaters.tabItems());
        items.addAll(SteamCrackers.tabItems());
        items.addAll(Polymerizers.tabItems());
        items.addAll(PrillingTowers.tabItems());
        items.addAll(CoolingTowers.tabItems());
        return items;
    }
}
