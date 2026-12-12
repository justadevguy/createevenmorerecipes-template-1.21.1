package com.more_recipes.even_more_recipes.industry2;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Industry II holder B: Cast Iron stepping stones (items 15-20). One line per sub-holder in each method, so parallel branches only add lines.
 */
public final class Industry2B {

    private Industry2B() {}

    public static void init() {
        com.more_recipes.even_more_recipes.industry2.castiron.potstill.PotStills.init();
        com.more_recipes.even_more_recipes.industry2.castiron.heater.CastIronHeaters.init();
        com.more_recipes.even_more_recipes.industry2.castiron.smelter.SmelterPots.init();
        com.more_recipes.even_more_recipes.industry2.castiron.flare.CastIronFlares.init();
        com.more_recipes.even_more_recipes.industry2.castiron.decor.CastIronDecor.init();
        com.more_recipes.even_more_recipes.industry2.castiron.sluice.Sluices.init();
    }

    public static void register(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.industry2.castiron.smelter.SmelterPots.register(modEventBus);
    }

    /** Inside {@code enqueueWork}: stress values, fuels, Display Sources, arm points. */
    public static void commonSetup() {
        com.more_recipes.even_more_recipes.industry2.castiron.potstill.PotStills.commonSetup();
        com.more_recipes.even_more_recipes.industry2.castiron.heater.CastIronHeaters.commonSetup();
        com.more_recipes.even_more_recipes.industry2.castiron.smelter.SmelterPots.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.industry2.castiron.potstill.PotStills.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.castiron.heater.CastIronHeaters.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.castiron.smelter.SmelterPots.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.castiron.flare.CastIronFlares.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.castiron.sluice.Sluices.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(com.more_recipes.even_more_recipes.industry2.castiron.potstill.PotStills.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry2.castiron.heater.CastIronHeaters.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry2.castiron.smelter.SmelterPots.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry2.castiron.flare.CastIronFlares.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry2.castiron.decor.CastIronDecor.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry2.castiron.sluice.Sluices.tabItems());
        return items;
    }
}
