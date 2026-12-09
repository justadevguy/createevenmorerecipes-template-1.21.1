package com.more_recipes.even_more_recipes.fluids;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteWorks;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaces;
import com.more_recipes.even_more_recipes.fluids.thermal_store.ThermalStores;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** F4b: the Cast Iron machines C6 Glass Tank Furnace, C7 Concrete Mixer, C8 Formwork and C11 Molten Salt Thermal Store (one hook line each in {@link FluidExpansion}). */
public final class CastIronB {

    private CastIronB() {}

    public static void init() {
        GlassTankFurnaces.init();
        ConcreteWorks.init();
        ThermalStores.init();
    }

    public static void register(IEventBus modEventBus) {
        GlassTankFurnaces.register(modEventBus);
        ThermalStores.register(modEventBus);
    }

    public static void commonSetup() {
        GlassTankFurnaces.commonSetup();
        ConcreteWorks.commonSetup();
        ThermalStores.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        GlassTankFurnaces.registerCapabilities(event);
        ConcreteWorks.registerCapabilities(event);
        ThermalStores.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(GlassTankFurnaces.tabItems());
        items.addAll(ConcreteWorks.tabItems());
        items.addAll(ThermalStores.tabItems());
        return items;
    }
}
