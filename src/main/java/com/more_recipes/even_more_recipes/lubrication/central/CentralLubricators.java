package com.more_recipes.even_more_recipes.lubrication.central;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Lubrication update: the Central Lubricator. Hooked into {@code Lubrication} with one line per method. */
public final class CentralLubricators {

    private CentralLubricators() {}

    /** Loading the class registers its blocks, items and block entities. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    /** In {@code enqueueWork}. */
    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        return new ArrayList<>();
    }
}
