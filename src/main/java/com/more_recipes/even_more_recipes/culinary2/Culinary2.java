package com.more_recipes.even_more_recipes.culinary2;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary2.dining.Dining;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmBushes;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmCrops;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmDecor;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmFoods;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmSpices;
import com.more_recipes.even_more_recipes.culinary2.industrial.Industrial;
import com.more_recipes.even_more_recipes.culinary2.meat.Meat;
import com.more_recipes.even_more_recipes.culinary2.meat.MeatFoods;
import com.more_recipes.even_more_recipes.culinary2.orchard.OrchardDecor;
import com.more_recipes.even_more_recipes.culinary2.orchard.OrchardFoods;
import com.more_recipes.even_more_recipes.culinary2.orchard.OrchardTrees;
import com.more_recipes.even_more_recipes.culinary2.pressing.Pressing;
import com.more_recipes.even_more_recipes.culinary2.world.World;
import com.more_recipes.even_more_recipes.culinary2.world.WorldFoods;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Hub of the Culinary II update ("Farm, orchard, kitchen and feast"; guide {@code guide/systems/culinary-2.md}), a bolt-on to the
 * Culinary update. Called from {@code Culinary}'s four hook methods. One sub-package per theme: chat 1 is the farm
 * ({@code farm/}: ten crops, three berry bushes, four herbs, four spices, the Large Spice Rack, the staples and the farm decor); chat 2 is the
 * orchard ({@code orchard/}: four fruit trees, the foods of the chat, the orchard decor) and the pressing machines ({@code pressing/}: Cold Press, Culturing Crock); chat 3 is the meat line
 * ({@code meat/}: Butcher's Block, Sausage Stuffer, BBQ Smoker, Wok Station, Soup Pot, Griddle and their foods); chat 4 is the world cuisines
 * ({@code world/}: Tortilla Press, Tandoor Oven, Sushi Counter, Sandwich Station, Steamer and their foods); chat 5 is dining
 * ({@code dining/}: six Feast blocks, Lunch Box / Thermos / Picnic Basket, Food Journal and Chef's Hat, Balanced Diet); chat 6 is the industrial kitchen
 * ({@code industrial/}: Dishwasher, Dirty Plate, Refrigerator, kitchen decor II; the Dairy &amp; Cannery Plant is a Grand Multiblock).
 * The table is {@code tools/culinary2/culinary2_table.py}; {@code tools/check_food2.py} compares it with the Java rows.
 */
public final class Culinary2 {

    private Culinary2() {}

    public static void init() {
        FarmCrops.init();
        FarmBushes.init();
        FarmSpices.init();
        FarmFoods.init();
        FarmDecor.init();
        OrchardTrees.init();
        OrchardFoods.init();
        OrchardDecor.init();
        Pressing.init();
        Meat.init();
        World.init();
        Dining.init();
        Industrial.init();
    }

    /** From {@code Culinary.register}: the mob effect and the attachment of the dining update. */
    public static void register(IEventBus modEventBus) {
        Dining.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: the fruit leaves burn, the pressing and meat machines get stress and a Display Link source. */
    public static void commonSetup() {
        OrchardTrees.commonSetup();
        Dining.commonSetup();
        Pressing.commonSetup();
        Meat.commonSetup();
        World.commonSetup();
        Industrial.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        FarmSpices.registerCapabilities(event);
        Pressing.registerCapabilities(event);
        Meat.registerCapabilities(event);
        World.registerCapabilities(event);
        Industrial.registerCapabilities(event);
    }

    /** Creative-tab items; the new crops are already in {@code CulinaryCrops.tabItems()} (they join its list). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(FarmBushes.tabItems());
        items.addAll(FarmSpices.tabItems());
        items.addAll(FarmFoods.tabItems());
        items.addAll(FarmDecor.tabItems());
        items.addAll(OrchardTrees.tabItems());
        items.addAll(Pressing.tabItems());
        items.addAll(OrchardFoods.tabItems());
        items.addAll(OrchardDecor.tabItems());
        items.addAll(Meat.tabItems());
        items.addAll(MeatFoods.tabItems());
        items.addAll(World.tabItems());
        items.addAll(WorldFoods.tabItems());
        items.addAll(Dining.tabItems());
        items.addAll(Industrial.tabItems());
        return items;
    }
}
