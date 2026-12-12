package com.more_recipes.even_more_recipes.industry2;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Industry II holder C: world, decor and utility machines (items 8 cold, 12-14). One line per sub-holder in each method, so parallel branches only add lines.
 */
public final class Industry2C {

    private Industry2C() {}

    public static void init() {
    }

    public static void register(IEventBus modEventBus) {
    }

    /** Inside {@code enqueueWork}: stress values, fuels, Display Sources, arm points. */
    public static void commonSetup() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        return items;
    }
}
