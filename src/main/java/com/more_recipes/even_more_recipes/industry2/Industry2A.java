package com.more_recipes.even_more_recipes.industry2;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Industry II holder A: Steel/Blazesteel: Distillation levels, heat, cold and metal (items 1-11). One line per sub-holder in each method, so parallel branches only add lines.
 */
public final class Industry2A {

    private Industry2A() {}

    public static void init() {
        com.more_recipes.even_more_recipes.industry2.heat.HeatBlocks.init();
        com.more_recipes.even_more_recipes.industry2.column.ColumnLevels.init();
    }

    public static void register(IEventBus modEventBus) {
    }

    /** Inside {@code enqueueWork}: stress values, fuels, Display Sources, arm points. */
    public static void commonSetup() {
        com.more_recipes.even_more_recipes.industry2.heat.HeatBlocks.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.industry2.heat.HeatBlocks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry2.column.ColumnLevels.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(com.more_recipes.even_more_recipes.industry2.heat.HeatBlocks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry2.column.ColumnLevels.tabItems());
        return items;
    }
}
