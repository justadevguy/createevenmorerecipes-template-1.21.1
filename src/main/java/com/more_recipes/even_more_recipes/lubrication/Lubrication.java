package com.more_recipes.even_more_recipes.lubrication;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.lubrication.can.OilCans;
import com.more_recipes.even_more_recipes.lubrication.central.CentralLubricators;
import com.more_recipes.even_more_recipes.lubrication.oiler.DripOilers;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Lubrication update: oils and greases make machines work faster (see {@link Lubrications} for the rules and
 * {@link Lubricant} for the grades). This holder owns the fluids, the grease items and the hook points; every
 * sub-system (Drip Oilers, Oil Cans, Central Lubricator) has its own sub-holder, hooked in with ONE line in each
 * method below (and one in {@code client/LubricationClient}). Guide: {@code guide/systems/lubrication.md}.
 */
public final class Lubrication {

    public static final DeferredItem<GreaseItem> GREASE = CreateEvenMoreRecipes.ITEMS.registerItem("grease",
        props -> new GreaseItem(props, "grease"), new Item.Properties());
    public static final DeferredItem<GreaseItem> GEAR_GREASE = CreateEvenMoreRecipes.ITEMS.registerItem("gear_grease",
        props -> new GreaseItem(props, "gear_grease"), new Item.Properties());
    public static final DeferredItem<GreaseItem> SYNTHETIC_GREASE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "synthetic_grease", props -> new GreaseItem(props, "synthetic_grease"), new Item.Properties());
    public static final DeferredItem<GreaseItem> BLAZING_GREASE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "blazing_grease", props -> new GreaseItem(props, "blazing_grease"), new Item.Properties().fireResistant());

    /** Spent Oil as Blaze Burner / Bellows fuel: 100 mB = 160 ticks (Plant Oil's 100 mB = 400). */
    public static final int SPENT_OIL_FUEL_AMOUNT = 100;
    public static final int SPENT_OIL_FUEL_TICKS = 160;

    private Lubrication() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items and block entities. */
    public static void init() {
        LubricationFluids.init();
        DripOilers.init();
        OilCans.init();
        CentralLubricators.init();
    }

    /** Called from the mod constructor: our own registers (Display Sources, ...). */
    public static void register(IEventBus modEventBus) {
        DripOilers.register(modEventBus);
        OilCans.register(modEventBus);
        CentralLubricators.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values, burner fuels, Display Sources, ... */
    public static void commonSetup() {
        BurnerFluidFuel.register(LubricationFluids.SPENT_OIL.source(), SPENT_OIL_FUEL_AMOUNT, SPENT_OIL_FUEL_TICKS);
        DripOilers.commonSetup();
        OilCans.commonSetup();
        CentralLubricators.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        DripOilers.registerCapabilities(event);
        OilCans.registerCapabilities(event);
        CentralLubricators.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(DripOilers.tabItems());
        items.addAll(OilCans.tabItems());
        items.addAll(CentralLubricators.tabItems());
        items.add(GREASE.toStack());
        items.add(GEAR_GREASE.toStack());
        items.add(SYNTHETIC_GREASE.toStack());
        items.add(BLAZING_GREASE.toStack());
        return items;
    }
}
