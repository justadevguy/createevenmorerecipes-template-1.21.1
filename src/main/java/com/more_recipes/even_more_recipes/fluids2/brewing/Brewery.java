package com.more_recipes.even_more_recipes.fluids2.brewing;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.carbonating.Carbonating;
import com.more_recipes.even_more_recipes.fluids2.juicing.Juicing;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Stage X1a of Fluid Expansion II (Line 1 Brewery, machines part 1): the Brewing Kettle with its tiers
 * ({@link Brewing}), the Juice Press ({@link Juicing}) and the Carbonator ({@link Carbonating}). One hook line per method
 * in {@code FluidExpansion2}.
 */
public final class Brewery {

    private Brewery() {}

    public static void init() {
        Brewing.init();
        Juicing.init();
        Carbonating.init();
    }

    public static void register(IEventBus modEventBus) {
        Brewing.register(modEventBus);
    }

    public static void commonSetup() {
        Brewing.commonSetup();
        Juicing.commonSetup();
        Carbonating.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Brewing.registerCapabilities(event);
        Juicing.registerCapabilities(event);
        Carbonating.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Brewing.tabItems());
        items.addAll(Juicing.tabItems());
        items.addAll(Carbonating.tabItems());
        return items;
    }
}
