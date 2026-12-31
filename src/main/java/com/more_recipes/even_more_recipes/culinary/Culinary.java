package com.more_recipes.even_more_recipes.culinary;

import com.more_recipes.even_more_recipes.culinary.custard.Custard;
import com.more_recipes.even_more_recipes.culinary.worldsweets.WorldSweets;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary.frozen.Frozen;
import com.more_recipes.even_more_recipes.culinary.crops.CulinaryCrops;
import com.more_recipes.even_more_recipes.culinary.decor.DiningDecor;
import com.more_recipes.even_more_recipes.culinary.crops.Perennials;
import com.more_recipes.even_more_recipes.culinary.bakery.Bakery;
import com.more_recipes.even_more_recipes.culinary.drinks.Drinks;
import com.more_recipes.even_more_recipes.culinary.eating.WellFed;
import com.more_recipes.even_more_recipes.culinary.kitchen.Kitchen;
import com.more_recipes.even_more_recipes.culinary.larder.Larder;
import com.more_recipes.even_more_recipes.culinary.chocolate.Chocolate;
import com.more_recipes.even_more_recipes.culinary.mithai.Mithai;
import com.more_recipes.even_more_recipes.culinary.parlour.Parlour;
import com.more_recipes.even_more_recipes.culinary.candy.Candy;
import com.more_recipes.even_more_recipes.culinary.pantry.Pantry;
import com.more_recipes.even_more_recipes.culinary.spices.Spices;
import com.more_recipes.even_more_recipes.culinary.twins.CulinaryTwins;
import com.more_recipes.even_more_recipes.culinary2.Culinary2;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Hub of the Culinary update ("A lot more foods and drinks"; guide {@code guide/systems/culinary.md}). One hook line per method
 * in {@code CreateEvenMoreRecipes}, one sub-holder per chat: chat 1 is the crops ({@link CulinaryCrops}, {@link Perennials}),
 * the Well Fed variety bonus ({@link WellFed}) and the spices ({@link Spices}); chat 2 is the bakery and kitchen ({@link Kitchen}),
 * chat 3 the sweets, dairy and preserves ({@link Larder}), chat 4 the drinks ({@link Drinks}), chat 5 the Compressed twins ({@link CulinaryTwins}), the dining decor ({@link DiningDecor}) and the Pantry ({@link Pantry}).
 */
public final class Culinary {

    private Culinary() {}

    public static void init() {
        CulinaryCrops.init();
        Perennials.init();
        Spices.init();
        Kitchen.init();
        Larder.init();
        Mithai.init();
        Chocolate.init();
        Frozen.init();
        Parlour.init();
        Candy.init();
        Custard.init();
        WorldSweets.init();
        com.more_recipes.even_more_recipes.culinary.boba.Boba.init();
        Drinks.init();
        Bakery.init();
        CulinaryTwins.init();
        Pantry.init();
        DiningDecor.init();
        Culinary2.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Sources of the kitchen machines. */
    public static void commonSetup() {
        Kitchen.commonSetup();
        Larder.commonSetup();
        Mithai.commonSetup();
        Chocolate.commonSetup();
        Frozen.commonSetup();
        Parlour.commonSetup();
        Candy.commonSetup();
        Custard.commonSetup();
        WorldSweets.commonSetup();
        Drinks.commonSetup();
        Bakery.commonSetup();
        CulinaryTwins.commonSetup();
        Pantry.commonSetup();
        Culinary2.commonSetup();
    }

    public static void register(IEventBus modEventBus) {
        WellFed.register(modEventBus);
        Bakery.register(modEventBus);
        com.more_recipes.even_more_recipes.culinary.chocolate.ChocolateBliss.register(modEventBus);
        com.more_recipes.even_more_recipes.culinary.frozen.Refreshed.register(modEventBus);
        Spices.register(modEventBus);
        Pantry.register(modEventBus);
        Culinary2.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Spices.registerCapabilities(event);
        Kitchen.registerCapabilities(event);
        Larder.registerCapabilities(event);
        Mithai.registerCapabilities(event);
        Chocolate.registerCapabilities(event);
        Frozen.registerCapabilities(event);
        Parlour.registerCapabilities(event);
        Candy.registerCapabilities(event);
        Custard.registerCapabilities(event);
        WorldSweets.registerCapabilities(event);
        Drinks.registerCapabilities(event);
        Bakery.registerCapabilities(event);
        CulinaryTwins.registerCapabilities(event);
        Pantry.registerCapabilities(event);
        Culinary2.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(CulinaryCrops.tabItems());
        items.addAll(Perennials.tabItems());
        items.addAll(Spices.tabItems());
        items.addAll(Kitchen.tabItems());
        items.addAll(Larder.tabItems());
        items.addAll(Mithai.tabItems());
        items.addAll(Chocolate.tabItems());
        items.addAll(Frozen.tabItems());
        items.addAll(Parlour.tabItems());
        items.addAll(Candy.tabItems());
        items.addAll(Custard.tabItems());
        items.addAll(WorldSweets.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.culinary.boba.Boba.tabItems());
        items.addAll(Drinks.tabItems());
        items.addAll(Bakery.tabItems());
        items.addAll(CulinaryTwins.tabItems());
        items.addAll(DiningDecor.tabItems());
        items.addAll(Pantry.tabItems());
        items.addAll(Culinary2.tabItems());
        return items;
    }
}
