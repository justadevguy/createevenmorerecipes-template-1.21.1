package com.more_recipes.even_more_recipes.trades;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.trades.bronze.Bronzeworks;
import com.more_recipes.even_more_recipes.trades.clay.Claycraft;
import com.more_recipes.even_more_recipes.trades.crafts.Handicrafts;
import com.more_recipes.even_more_recipes.trades.farm.Farmcraft;
import com.more_recipes.even_more_recipes.trades.late.Latecraft;
import com.more_recipes.even_more_recipes.trades.fine.Finecraft;
import com.more_recipes.even_more_recipes.trades.fibre.Fibrecraft;
import com.more_recipes.even_more_recipes.trades.forage.Foragecraft;
import com.more_recipes.even_more_recipes.trades.leather.Leathercraft;
import com.more_recipes.even_more_recipes.trades.tiers.TradeDecor;
import com.more_recipes.even_more_recipes.trades.tiers.TradeTiers;
import com.more_recipes.even_more_recipes.trades.water.Waterworks;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Hub of the Trades update (Workshop Machines: 60 new Workshop-base benches; guide {@code guide/systems/trades.md}, plan memory
 * {@code workshop-machines-plan}). Hooked from {@code Frontier} with one line per method; every chat registers in its own
 * sub-holder (chat 1: {@link Fibrecraft}, package {@code trades/fibre/}) and adds ONE line per method here.
 */
public final class Trades {

    private Trades() {}

    public static void init() {
        Fibrecraft.init(); // chat 1
        Leathercraft.init(); // chat 2
        Claycraft.init(); // chat 3
        Farmcraft.init(); // chat 4
        Foragecraft.init(); // chat 5
        Handicrafts.init(); // chat 6
        Waterworks.init(); // chat 7
        Finecraft.init(); // chat 8
        Bronzeworks.init(); // chat 9
        Latecraft.init(); // chat 10
        TradeTiers.init(); // chat 11
        TradeDecor.init(); // chat 11
        // one line per chat sub-holder: Xxx.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values, Display Sources, fire. */
    public static void commonSetup() {
        Fibrecraft.commonSetup(); // chat 1
        Leathercraft.commonSetup(); // chat 2
        Claycraft.commonSetup(); // chat 3
        Farmcraft.commonSetup(); // chat 4
        Foragecraft.commonSetup(); // chat 5
        Handicrafts.commonSetup(); // chat 6
        Waterworks.commonSetup(); // chat 7
        Finecraft.commonSetup(); // chat 8
        Bronzeworks.commonSetup(); // chat 9
        Latecraft.commonSetup(); // chat 10
        TradeTiers.commonSetup(); // chat 11
        TradeDecor.commonSetup(); // chat 11
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Fibrecraft.registerCapabilities(event); // chat 1
        Leathercraft.registerCapabilities(event); // chat 2
        Claycraft.registerCapabilities(event); // chat 3
        Farmcraft.registerCapabilities(event); // chat 4
        Foragecraft.registerCapabilities(event); // chat 5
        Handicrafts.registerCapabilities(event); // chat 6
        Waterworks.registerCapabilities(event); // chat 7
        Finecraft.registerCapabilities(event); // chat 8
        Bronzeworks.registerCapabilities(event); // chat 9
        Latecraft.registerCapabilities(event); // chat 10
        TradeTiers.registerCapabilities(event); // chat 11
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(Fibrecraft.tabItems()); // chat 1
        items.addAll(Leathercraft.tabItems()); // chat 2
        items.addAll(Claycraft.tabItems()); // chat 3
        items.addAll(Farmcraft.tabItems()); // chat 4
        items.addAll(Foragecraft.tabItems()); // chat 5
        items.addAll(Handicrafts.tabItems()); // chat 6
        items.addAll(Waterworks.tabItems()); // chat 7
        items.addAll(Finecraft.tabItems()); // chat 8
        items.addAll(Bronzeworks.tabItems()); // chat 9
        items.addAll(Latecraft.tabItems()); // chat 10
        items.addAll(TradeTiers.tabItems()); // chat 11
        items.addAll(TradeDecor.tabItems()); // chat 11
        return items;
    }
}
