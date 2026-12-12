package com.more_recipes.even_more_recipes.industry2;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.industry2.world.decor.WorldDecor;
import com.more_recipes.even_more_recipes.industry2.world.paver.AsphaltPavers;
import com.more_recipes.even_more_recipes.industry2.world.press.EnchantmentPresses;
import com.more_recipes.even_more_recipes.industry2.world.trap.CryogenicTraps;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Industry II holder C: world, decor and utility machines (items 8 cold, 12-14). One line per sub-holder in each method, so parallel branches only add lines.
 */
public final class Industry2C {

    private Industry2C() {}

    public static void init() {
        CryogenicTraps.init();
        AsphaltPavers.init();
        EnchantmentPresses.init();
        WorldDecor.init();
    }

    public static void register(IEventBus modEventBus) {
    }

    /** Inside {@code enqueueWork}: stress values, fuels, Display Sources, arm points. */
    public static void commonSetup() {
        AsphaltPavers.commonSetup();
        EnchantmentPresses.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CryogenicTraps.registerCapabilities(event);
        AsphaltPavers.registerCapabilities(event);
        EnchantmentPresses.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(CryogenicTraps.tabItems());
        items.addAll(AsphaltPavers.tabItems());
        items.addAll(EnchantmentPresses.tabItems());
        items.addAll(WorldDecor.tabItems());
        return items;
    }
}
