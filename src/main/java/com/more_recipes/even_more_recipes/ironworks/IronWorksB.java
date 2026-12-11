package com.more_recipes.even_more_recipes.ironworks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.ironworks.boiler.PressureCookerBoilers;
import com.more_recipes.even_more_recipes.ironworks.cookware.Cookware;
import com.more_recipes.even_more_recipes.ironworks.depot.FluidDepots;
import com.more_recipes.even_more_recipes.ironworks.hammer.CastIronTripHammers;
import com.more_recipes.even_more_recipes.ironworks.radiator.CastIronRadiators;
import com.more_recipes.even_more_recipes.ironworks.scrap.ScrapYards;
import com.more_recipes.even_more_recipes.ironworks.slag.SlagGranulators;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Aggregator for Iron Works stages I6-I9, I12-I14.
 */
public final class IronWorksB {

    private IronWorksB() {}

    public static void init() {
        // I6 Trip Hammer
        CastIronTripHammers.init();
        // I7 Slag Granulator
        SlagGranulators.init();
        // I8 Cast Iron Radiator
        CastIronRadiators.init();
        // I9 Pressure Cooker Boiler
        PressureCookerBoilers.init();
        // I12 Cookware
        Cookware.init();
        // I13 Scrap Yard
        ScrapYards.init();
        // I14 Fluid Depot
        FluidDepots.init();
    }

    public static void register(IEventBus bus) {
    }

    public static void commonSetup() {
        CastIronTripHammers.commonSetup();
        CastIronRadiators.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CastIronTripHammers.registerCapabilities(event);
        SlagGranulators.registerCapabilities(event);
        CastIronRadiators.registerCapabilities(event);
        PressureCookerBoilers.registerCapabilities(event);
        ScrapYards.registerCapabilities(event);
        FluidDepots.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CastIronTripHammers.tabItem());
        items.addAll(SlagGranulators.tabItems());
        items.addAll(CastIronRadiators.tabItems());
        items.addAll(PressureCookerBoilers.tabItems());
        items.addAll(Cookware.tabItems());
        items.addAll(ScrapYards.tabItems());
        items.addAll(FluidDepots.tabItems());
        return items;
    }
}
