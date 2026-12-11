package com.more_recipes.even_more_recipes.ironworks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.ironworks.decor.IronWorksDecor;
import com.more_recipes.even_more_recipes.ironworks.mechanics.IronWorksMechanics;
import com.more_recipes.even_more_recipes.ironworks.tiers.IronWorksTiers;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Aggregator for Iron Works stages I10 (tier gaps), I15 (mechanics), I16 (decor & traps).
 */
public final class IronWorksC {

    private IronWorksC() {}

    public static void init() {
        IronWorksTiers.init();
        IronWorksMechanics.init();
        IronWorksDecor.init();
    }

    public static void register(IEventBus bus) {
    }

    public static void commonSetup() {
        IronWorksTiers.commonSetup();
        IronWorksMechanics.commonSetup();
        IronWorksDecor.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        IronWorksTiers.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(IronWorksTiers.tabItems());
        items.addAll(IronWorksMechanics.tabItems());
        items.addAll(IronWorksDecor.tabItems());
        return items;
    }
}
