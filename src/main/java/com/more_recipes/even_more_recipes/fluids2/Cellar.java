package com.more_recipes.even_more_recipes.fluids2;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.beertap.BeverageTaps;
import com.more_recipes.even_more_recipes.fluids2.cask.Casks;
import com.more_recipes.even_more_recipes.fluids2.coffee.Coffee;
import com.more_recipes.even_more_recipes.fluids2.decor.CellarDecor;
import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Stage X1b of Fluid Expansion II (Line 1 Brewery, part 2): the Wooden Casks and the aging recipes ({@link Casks}), the
 * Beverage Tap ({@link BeverageTaps}), the drink items and the Mug ({@link Fluids2Drinks}), the Coffee Bush
 * ({@link Coffee}) and the cellar decor ({@link CellarDecor}). One hook line per method in {@code FluidExpansion2}.
 */
public final class Cellar {

    private Cellar() {}

    public static void init() {
        Casks.init();
        BeverageTaps.init();
        Fluids2Drinks.init();
        Coffee.init();
        CellarDecor.init();
    }

    public static void register(IEventBus modEventBus) {
        Casks.register(modEventBus);
    }

    public static void commonSetup() {
        Casks.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Casks.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Casks.tabItems());
        items.add(BeverageTaps.BEVERAGE_TAP_ITEM.toStack());
        items.addAll(CellarDecor.tabItems());
        items.addAll(Coffee.tabItems());
        items.add(Fluids2Drinks.MUG.toStack());
        for (DeferredItem<?> drink : Fluids2Drinks.ITEMS.values())
            items.add(drink.toStack());
        return items;
    }
}
