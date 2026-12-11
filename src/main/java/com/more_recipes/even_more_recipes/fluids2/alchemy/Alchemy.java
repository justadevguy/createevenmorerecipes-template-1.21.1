package com.more_recipes.even_more_recipes.fluids2.alchemy;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.propellant.Propellants;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Stage X5 of Fluid Expansion II: Line 8 Propellants and Fire, Line 10 Nether and End Alchemy, Line 11 Pharmacy, Line 12
 * Mining. One hook line per method in {@code FluidExpansion2}; each line is its own sub-holder.
 */
public final class Alchemy {

    private Alchemy() {}

    public static void init() {
        Propellants.init();
    }

    public static void register(IEventBus modEventBus) {
        Propellants.register(modEventBus);
    }

    public static void commonSetup() {
        Propellants.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Propellants.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Propellants.tabItems());
        return items;
    }
}
