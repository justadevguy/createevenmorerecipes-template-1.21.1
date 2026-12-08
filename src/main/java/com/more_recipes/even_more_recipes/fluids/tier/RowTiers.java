package com.more_recipes.even_more_recipes.fluids.tier;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids.dip.DipTiers;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentationTiers;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** F10c holder: the Parallel and Routed Dip Tanks and Fermentation Vats. One hook per method in {@code FluidExpansion}. */
public final class RowTiers {

    private RowTiers() {}

    public static void init() {
        DipTiers.init();
        FermentationTiers.init();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        DipTiers.registerCapabilities(event);
        FermentationTiers.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(DipTiers.tabItems());
        items.addAll(FermentationTiers.tabItems());
        return items;
    }
}
